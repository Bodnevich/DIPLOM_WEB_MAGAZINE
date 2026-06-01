package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdResponse;
import ru.skypro.homework.dto.UpdateUserRequest;
import ru.skypro.homework.dto.UserResponse;
import ru.skypro.homework.service.UserService;

import java.util.Objects;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        return ResponseEntity.ok(userService.getCurrentUser(authentication.getName()));
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestBody(required = false) UpdateUserRequest request,
            Authentication authentication) {

        if (Objects.nonNull(request)) {
            userService.updateProfile(authentication.getName(), request);
        }

        return ResponseEntity.ok(userService.getCurrentUser(authentication.getName()));
    }

    @PatchMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> updateAvatar(
            @RequestParam("avatar") MultipartFile avatar,
            Authentication authentication) {

        if (!avatar.isEmpty()) {
            userService.updateAvatar(authentication.getName(), avatar);
        }

        return ResponseEntity.ok(userService.getCurrentUser(authentication.getName()));
    }

    @GetMapping("/{userId}/ads")
    public ResponseEntity<Page<AdResponse>> getAdsByUser(@PathVariable Long userId, Pageable pageable) {
        Page<AdResponse> ads = userService.getAdsByUser(userId, pageable);
        return ResponseEntity.ok(ads);
    }
}
