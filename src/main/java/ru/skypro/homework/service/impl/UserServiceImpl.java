package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdResponse;
import ru.skypro.homework.dto.UpdateUserRequest;
import ru.skypro.homework.dto.UserResponse;
import ru.skypro.homework.entity.User;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

import javax.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AdRepository adRepository;
    private final UserMapper userMapper;
    private final AdMapper adMapper;
    private final ImageService imageService;

    @Override
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void updateProfile(String username, UpdateUserRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        userRepository.save(user);
    }

    @Override
    @Transactional
    public UserResponse updateAvatar(String username, MultipartFile avatar) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (avatar != null && !avatar.isEmpty()) {
            if (user.getAvatarUrl() != null) {
                imageService.deleteImage(user.getAvatarUrl());
            }
            String avatarUrl = imageService.saveImage(avatar, "users");
            user.setAvatarUrl(avatarUrl);
            userRepository.save(user);
        }
        return userMapper.toDto(user);
    }

    @Override
    public Page<AdResponse> getAdsByUser(Long userId, Pageable pageable) {
        return adRepository.findByAuthorId(userId, pageable)
                .map(adMapper::toDto);
    }
}