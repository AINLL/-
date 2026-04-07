package com.example.novel.service;

import com.example.novel.domain.Comment;
import com.example.novel.domain.Novel;
import com.example.novel.domain.User;
import com.example.novel.dto.CommentCreateRequest;
import com.example.novel.dto.CommentThreadDto;
import com.example.novel.repository.CommentRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final NovelRepository novelRepository;
    private final UserRepository userRepository;

    public CommentService(
            CommentRepository commentRepository,
            NovelRepository novelRepository,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.novelRepository = novelRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentThreadDto> listForNovel(long novelId) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        List<Comment> all = commentRepository.findAllByNovelForTree(novel);
        Map<Long, List<Comment>> byParent = new HashMap<>();
        List<Comment> roots = new ArrayList<>();
        for (Comment c : all) {
            if (c.getParent() == null) {
                roots.add(c);
            } else {
                byParent.computeIfAbsent(c.getParent().getId(), k -> new ArrayList<>()).add(c);
            }
        }
        List<CommentThreadDto> out = new ArrayList<>();
        for (Comment r : roots) {
            out.add(toThread(r, byParent));
        }
        Collections.reverse(out);
        return out;
    }

    private CommentThreadDto toThread(Comment c, Map<Long, List<Comment>> byParent) {
        List<Comment> children = byParent.getOrDefault(c.getId(), List.of());
        List<CommentThreadDto> replies = children.stream()
                .map(ch -> toThread(ch, byParent))
                .toList();
        return new CommentThreadDto(
                c.getId(),
                c.getUser().getNickname(),
                c.getContent(),
                c.getCreatedAt(),
                replies
        );
    }

    @Transactional
    public CommentThreadDto add(long novelId, Long userId, CommentCreateRequest request) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Comment parent = null;
        if (request.parentId() != null) {
            parent = commentRepository.findById(request.parentId())
                    .orElseThrow(() -> new IllegalArgumentException("父评论不存在"));
            if (!parent.getNovel().getId().equals(novel.getId())) {
                throw new IllegalArgumentException("父评论不属于该作品");
            }
        }
        Comment c = Comment.builder()
                .novel(novel)
                .user(user)
                .content(request.content())
                .parent(parent)
                .createdAt(Instant.now())
                .build();
        commentRepository.save(c);
        return new CommentThreadDto(c.getId(), user.getNickname(), c.getContent(), c.getCreatedAt(), List.of());
    }
}
