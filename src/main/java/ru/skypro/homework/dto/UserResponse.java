package ru.skypro.homework.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String firstName;
    private String lastName;
    private String phone;
    private String role;
    private String avatarUrl;
    private LocalDateTime createdAt;
}
