package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageService {
    String saveImage(MultipartFile file, String subDir); // subDir = "ads" или "users"
    void deleteImage(String imageUrl);
    byte[] getImage(String imageUrl);
}
