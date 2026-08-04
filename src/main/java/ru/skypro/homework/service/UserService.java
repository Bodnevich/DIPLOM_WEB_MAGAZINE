package ru.skypro.homework.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdResponse;
import ru.skypro.homework.dto.UpdateUserRequest;
import ru.skypro.homework.dto.UserResponse;

public interface UserService {
    void updateProfile(String username, UpdateUserRequest request);
    UserResponse getCurrentUser(String username);
    UserResponse updateAvatar(String username, MultipartFile avatar);
    Page<AdResponse> getAdsByUser(Long userId, Pageable pageable);
}