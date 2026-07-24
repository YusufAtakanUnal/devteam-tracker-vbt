package com.teamtracker.vbt.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequest {

    @NotBlank
    private String content;

    // authorId artik istemciden alinmaz; yorumun yazari giris yapan kullanicidir.

    @NotNull
    private Long taskId;
}
