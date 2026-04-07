package com.example.novel.service;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.NovelTip;
import com.example.novel.domain.User;
import com.example.novel.dto.NovelTipRequest;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.NovelTipRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class NovelTipService {

    private final NovelTipRepository novelTipRepository;
    private final NovelRepository novelRepository;
    private final UserRepository userRepository;

    public NovelTipService(
            NovelTipRepository novelTipRepository,
            NovelRepository novelRepository,
            UserRepository userRepository
    ) {
        this.novelTipRepository = novelTipRepository;
        this.novelRepository = novelRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void tip(Long userId, long novelId, NovelTipRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        if (novel.getAuditStatus() != ContentAuditStatus.APPROVED) {
            throw new IllegalArgumentException("作品未上架，无法投喂");
        }
        if (novel.getAuthor().getId().equals(userId)) {
            throw new IllegalArgumentException("不能给自己的作品投喂");
        }
        BigDecimal amount = request.amountCoins();
        if (user.getCoinBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("书币余额不足");
        }
        user.setCoinBalance(user.getCoinBalance().subtract(amount));
        User author = novel.getAuthor();
        author.setCoinBalance(author.getCoinBalance().add(amount));
        novelTipRepository.save(NovelTip.builder()
                .user(user)
                .novel(novel)
                .amountCoins(amount)
                .message(request.message())
                .createdAt(Instant.now())
                .build());
    }
}
