package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.TagRequest;
import com.teamtracker.vbt.dto.response.TagResponse;
import com.teamtracker.vbt.model.Tag;
import org.springframework.stereotype.Component;

// TagRequest <-> Tag <-> TagResponse dönüşümleri.
@Component
public class TagMapper {

    public Tag toEntity(TagRequest req) {
        Tag tag = new Tag();
        tag.setName(req.getName());
        return tag;
    }

    public TagResponse toResponse(Tag tag) {
        return TagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .build();
    }
}
