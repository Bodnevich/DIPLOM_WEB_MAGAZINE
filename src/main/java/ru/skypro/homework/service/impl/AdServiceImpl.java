package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdResponse;
import ru.skypro.homework.dto.CreateAdRequest;
import ru.skypro.homework.dto.UpdateAdRequest;
import ru.skypro.homework.entity.Ad;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.User;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;

import javax.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final ImageService imageService;

    @Override
    public Page<AdResponse> findAll(Pageable pageable) {
        return adRepository.findAll(pageable).map(adMapper::toDto);
    }

    @Override
    public AdResponse findById(Long id) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ad not found"));
        return adMapper.toDto(ad);
    }

    @Override
    @Transactional
    public AdResponse create(CreateAdRequest request, MultipartFile image, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        Ad ad = adMapper.toEntity(request);
        ad.setAuthor(author);
        if (image != null && !image.isEmpty()) {
            String imageUrl = imageService.saveImage(image, "ads");
            ad.setImageUrl(imageUrl);
        }
        Ad saved = adRepository.save(ad);
        return adMapper.toDto(saved);
    }

    @Override
    @Transactional
    public AdResponse update(Long id, UpdateAdRequest request, String username) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ad not found"));
        checkAccess(ad, username); // проверка: админ или владелец
        adMapper.updateEntity(ad, request);
        return adMapper.toDto(ad);
    }

    @Override
    @Transactional
    public void delete(Long id, String username) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ad not found"));
        checkAccess(ad, username);
        if (ad.getImageUrl() != null) {
            imageService.deleteImage(ad.getImageUrl());
        }
        adRepository.delete(ad);
    }

    @Override
    @Transactional
    public void updateImage(Long id, MultipartFile image, String username) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ad not found"));
        checkAccess(ad, username);
        if (image != null && !image.isEmpty()) {
            if (ad.getImageUrl() != null) {
                imageService.deleteImage(ad.getImageUrl());
            }
            String newImageUrl = imageService.saveImage(image, "ads");
            ad.setImageUrl(newImageUrl);
            adRepository.save(ad);
        }
    }

    private void checkAccess(Ad ad, String username) {
        User author = ad.getAuthor();
        boolean isAdmin = author.getRole() == Role.ADMIN;
        boolean isOwner = author.getUsername().equals(username);
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Access denied");
        }
    }
}
