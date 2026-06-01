package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.*;
import ru.skypro.homework.entity.Ad;
import ru.skypro.homework.entity.User;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.CommentService;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
public class AdController {

    private final AdService adService;
    private final CommentService commentService;   // добавлено
    private final UserRepository userRepository;
    private final AdMapper adMapper;
    private final AdRepository adRepository;

    @GetMapping
    public ResponseEntity<Page<AdResponse>> getAllAds(Pageable pageable) {
        return ResponseEntity.ok(adService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdResponse> getAd(@PathVariable Long id) {
        return ResponseEntity.ok(adService.findById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AdResponse> createAd(
            @Valid @RequestPart("ad") CreateAdRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication) {
        String username = authentication.getName();
        AdResponse created = adService.create(request, image, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AdResponse> updateAd(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAdRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(adService.update(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteAd(@PathVariable Long id, Authentication authentication) {
        adService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getCommentsByAd(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.getCommentsByAd(id));   // исправлено
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication) {
        CommentResponse comment = commentService.addComment(id, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> updateAdImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image,
            Authentication authentication) {
        adService.updateImage(id, image, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<AdResponse>> getMyAds(Authentication authentication, Pageable pageable) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return ResponseEntity.ok(adRepository.findByAuthorId(user.getId(), pageable).map(adMapper::toDto));
    }
}
