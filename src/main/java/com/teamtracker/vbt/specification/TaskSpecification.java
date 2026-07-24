package com.teamtracker.vbt.specification;

import com.teamtracker.vbt.model.Priority;
import com.teamtracker.vbt.model.Section;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.model.TaskStatus;
import com.teamtracker.vbt.model.TaskType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

// Her kriter ayri bir Specification parcasi. Parametre null ise o kriter uygulanmaz (null doner).
public class TaskSpecification {

    public static Specification<Task> hasSection(Section section) {
        return (root, query, cb) ->
                section == null ? null : cb.equal(root.get("section"), section);
    }

    public static Specification<Task> hasType(TaskType type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Task> hasStatus(TaskStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Task> hasPriority(Priority priority) {
        return (root, query, cb) ->
                priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    // Etiket adina gore filtreleme (tags iliskisine join)
    public static Specification<Task> hasTag(String tagName) {
        return (root, query, cb) -> {
            if (tagName == null || tagName.isBlank()) {
                return null;
            }
            query.distinct(true); // join sonrasi tekrar eden satirlari onle
            return cb.equal(root.join("tags").get("name"), tagName);
        };
    }

    public static Specification<Task> assignedTo(Long userId) {
        return (root, query, cb) ->
                userId == null ? null : cb.equal(root.get("assignee").get("id"), userId);
    }

    // dueDate verilen araliktaysa (start/end'den biri veya ikisi verilebilir)
    public static Specification<Task> betweenDates(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) {
                return null;
            }
            if (start != null && end != null) {
                return cb.between(root.get("dueDate"), start, end);
            }
            if (start != null) {
                return cb.greaterThanOrEqualTo(root.get("dueDate"), start);
            }
            return cb.lessThanOrEqualTo(root.get("dueDate"), end);
        };
    }
}
