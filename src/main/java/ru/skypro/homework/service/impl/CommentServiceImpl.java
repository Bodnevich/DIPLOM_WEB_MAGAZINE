package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.CommentResponse;
import ru.skypro.homework.dto.CreateCommentRequest;
import ru.skypro.homework.entity.Ad;
import ru.skypro.homework.entity.Comment;
import ru.skypro.homework.entity.User;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CommentService;

import javax.persistence.EntityNotFoundException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    @Override
    public List<CommentResponse> getCommentsByAd(Long adId) {
        List<Comment> comments = commentRepository.findByAdIdOrderByCreatedAtAsc(adId);
        return comments.stream().map(commentMapper::toDto).toList();
    }

    @Override
    @Transactional
    public CommentResponse addComment(Long adId, CreateCommentRequest request, String username) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new EntityNotFoundException("Ad not found"));
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        Comment comment = commentMapper.toEntity(request);
        comment.setAd(ad);
        comment.setAuthor(author);
        Comment saved = commentRepository.save(comment);
        return commentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long commentId, CreateCommentRequest request, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found"));
        checkAccess(comment, username);
        comment.setText(request.getText());
        return commentMapper.toDto(comment);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found"));
        checkAccess(comment, username);
        commentRepository.delete(comment);
    }

    private void checkAccess(Comment comment, String username) {
        User author = comment.getAuthor();
        boolean isOwner = author.getUsername().equals(username);
        boolean isAdmin = author.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Access denied");
        }
    }
}