package ru.skypro.homework.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdResponse {
    private Long id;
    private String title;
    private String description;
    private Integer price;
    private String imageUrl;
    private LocalDateTime createdAt;
    private Long authorId;
    private String authorName;
}
