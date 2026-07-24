package com.teamtracker.vbt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.teamtracker.vbt.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
    Tag findByName(String name);
}
