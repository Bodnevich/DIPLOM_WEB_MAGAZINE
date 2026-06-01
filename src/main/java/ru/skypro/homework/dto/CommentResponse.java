package ru.skypro.homework.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {
    private  Long id;
    private  String text;
    private LocalDateTime createdAt;
    private Long authorId;
    private String authorName;
}
