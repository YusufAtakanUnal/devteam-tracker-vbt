package com.teamtracker.vbt.specification;

import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.WorkLog;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

// Raporlama kriterleri: kullanici + proje + rol + tarih araligi tek sorguda birlesir.
public class WorkLogSpecification {

    public static Specification<WorkLog> hasUser(Long userId) {
        return (root, query, cb) ->
                userId == null ? null : cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<WorkLog> hasProject(Long projectId) {
        return (root, query, cb) ->
                projectId == null ? null : cb.equal(root.get("project").get("id"), projectId);
    }

    // Calisan kisinin rolune gore (user.role)
    public static Specification<WorkLog> hasRole(Role role) {
        return (root, query, cb) ->
                role == null ? null : cb.equal(root.get("user").get("role"), role);
    }

    public static Specification<WorkLog> betweenDates(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) {
                return null;
            }
            if (start != null && end != null) {
                return cb.between(root.get("date"), start, end);
            }
            if (start != null) {
                return cb.greaterThanOrEqualTo(root.get("date"), start);
            }
            return cb.lessThanOrEqualTo(root.get("date"), end);
        };
    }
}
