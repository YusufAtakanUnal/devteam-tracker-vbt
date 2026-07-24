package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Tag;
import com.teamtracker.vbt.repository.TagRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Etiket (tag) iş kuralları: CRUD. Etiket adı benzersizdir.
@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
    }

    public Tag createTag(Tag tag) {
        return tagRepository.save(tag);
    }

    public Tag updateTag(Long id, Tag tag) {
        Tag existing = getTagById(id);
        existing.setName(tag.getName());
        return tagRepository.save(existing);
    }

    public void deleteTag(Long id) {
        tagRepository.deleteById(id);
    }
}
