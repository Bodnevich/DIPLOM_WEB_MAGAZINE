package ru.skypro.homework.service;

import ru.skypro.homework.dto.CommentResponse;
import ru.skypro.homework.dto.CreateCommentRequest;

import java.util.List;

public interface CommentService {
    List<CommentResponse> getCommentsByAd(Long adId);
    CommentResponse addComment(Long adId, CreateCommentRequest request, String username);
    CommentResponse updateComment(Long commentId, CreateCommentRequest request, String username);
    void deleteComment(Long commentId, String username);
}
