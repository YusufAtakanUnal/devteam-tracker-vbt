package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.TagRequest;
import com.teamtracker.vbt.dto.response.TagResponse;
import com.teamtracker.vbt.mapper.TagMapper;
import com.teamtracker.vbt.model.Tag;
import com.teamtracker.vbt.service.TagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Etiket (tag) CRUD uçları. Etiketler görevlere many-to-many bağlanır ve filtrelemede kullanılır.
@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;
    private final TagMapper tagMapper;

    public TagController(TagService tagService, TagMapper tagMapper) {
        this.tagService = tagService;
        this.tagMapper = tagMapper;
    }

    @GetMapping
    public List<TagResponse> getAllTags() {
        return tagService.getAllTags().stream()
                .map(tagMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TagResponse getTagById(@PathVariable Long id) {
        return tagMapper.toResponse(tagService.getTagById(id));
    }

    @PostMapping
    public TagResponse createTag(@Valid @RequestBody TagRequest request) {
        Tag tag = tagMapper.toEntity(request);
        return tagMapper.toResponse(tagService.createTag(tag));
    }

    @PutMapping("/{id}")
    public TagResponse updateTag(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        Tag tag = tagMapper.toEntity(request);
        return tagMapper.toResponse(tagService.updateTag(id, tag));
    }

    @DeleteMapping("/{id}")
    public void deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
    }
}
