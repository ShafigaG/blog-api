package com.shafigag.mb.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePostRequest {
    @NotBlank(message = "Title cannot be empty.")
    @Size(min = 1, max = 140, message = "Title must be at most 140 characters.")
    private String title;

    @NotBlank(message = "Content cannot be empty.")
    private String content;

    @NotNull(message = "User id is required.")
    private Long userId;

    public @NotBlank(message = "Title cannot be empty.") @Size(min = 1, max = 140, message = "Title must be at most 140 characters.") String getTitle() {
        return title;
    }

    public void setTitle(@NotBlank(message = "Title cannot be empty.") @Size(min = 1, max = 140, message = "Title must be at most 140 characters.") String title) {
        this.title = title;
    }

    public @NotBlank(message = "Content cannot be empty.") String getContent() {
        return content;
    }

    public void setContent(@NotBlank(message = "Content cannot be empty.") String content) {
        this.content = content;
    }

    public @NotNull(message = "User id is required.") Long getUserId() {
        return userId;
    }

    public void setUserId(@NotNull(message = "User id is required.") Long userId) {
        this.userId = userId;
    }
}
