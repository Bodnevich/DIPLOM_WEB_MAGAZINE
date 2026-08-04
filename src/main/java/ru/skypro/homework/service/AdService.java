package ru.skypro.homework.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdResponse;
import ru.skypro.homework.dto.CreateAdRequest;
import ru.skypro.homework.dto.UpdateAdRequest;

public interface AdService {
    Page<AdResponse> findAll(Pageable pageable);
    AdResponse findById(Long id);
    AdResponse create(CreateAdRequest request, MultipartFile image, String username);
    AdResponse update(Long id, UpdateAdRequest request, String username);
    void delete(Long id, String username);
    void updateImage(Long id, MultipartFile image, String username);
}
