package com.example.novel.service;

import com.example.novel.domain.AuthorProfile;
import com.example.novel.domain.AuthorProfileStatus;
import com.example.novel.domain.OrderStatus;
import com.example.novel.domain.OrderType;
import com.example.novel.domain.RechargeOrder;
import com.example.novel.domain.Role;
import com.example.novel.domain.User;
import com.example.novel.dto.AuthorApplyRequest;
import com.example.novel.dto.ProfileUpdateRequest;
import com.example.novel.dto.RechargeRecordDto;
import com.example.novel.dto.RechargeRequest;
import com.example.novel.dto.UserProfileDto;
import com.example.novel.repository.AuthorProfileRepository;
import com.example.novel.repository.RechargeOrderRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class UserAccountService {

    private final UserRepository userRepository;
    private final RechargeOrderRepository rechargeOrderRepository;
    private final AuthorProfileRepository authorProfileRepository;

    public UserAccountService(
            UserRepository userRepository,
            RechargeOrderRepository rechargeOrderRepository,
            AuthorProfileRepository authorProfileRepository
    ) {
        this.userRepository = userRepository;
        this.rechargeOrderRepository = rechargeOrderRepository;
        this.authorProfileRepository = authorProfileRepository;
    }

    @Transactional
    public UserProfileDto applyAuthor(Long userId, AuthorApplyRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (user.getRole() == Role.AUTHOR || user.getRole() == Role.ADMIN) {
            return toProfile(user);
        }
        String pen = request.penName().trim();
        if (authorProfileRepository.existsByPenNameIgnoreCase(pen)) {
            throw new IllegalArgumentException("笔名已被占用");
        }
        var existing = authorProfileRepository.findByUser(user);
        if (existing.isPresent()) {
            AuthorProfile p = existing.get();
            if (p.getStatus() == AuthorProfileStatus.PENDING) {
                throw new IllegalArgumentException("您已有待审核的作家申请");
            }
            if (p.getStatus() == AuthorProfileStatus.ACTIVE) {
                throw new IllegalArgumentException("已是签约作家");
            }
            if (p.getStatus() == AuthorProfileStatus.BANNED) {
                throw new IllegalArgumentException("账号已被封禁，无法申请");
            }
            if (p.getStatus() == AuthorProfileStatus.REJECTED) {
                if (authorProfileRepository.existsByPenNameIgnoreCase(pen) && !p.getPenName().equalsIgnoreCase(pen)) {
                    throw new IllegalArgumentException("笔名已被占用");
                }
                p.setPenName(pen);
                p.setStatus(AuthorProfileStatus.PENDING);
                p.setCreatedAt(Instant.now());
                authorProfileRepository.save(p);
                return toProfile(user);
            }
        }
        Instant now = Instant.now();
        authorProfileRepository.save(AuthorProfile.builder()
                .user(user)
                .penName(pen)
                .status(AuthorProfileStatus.PENDING)
                .createdAt(now)
                .build());
        return toProfile(user);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (request.nickname() != null && !request.nickname().isBlank()) {
            user.setNickname(request.nickname().trim());
        }
        if (request.email() != null) {
            user.setEmail(request.email().isBlank() ? null : request.email().trim());
        }
        if (request.sex() != null) {
            user.setSex(request.sex());
        }
        if (request.photoUrl() != null) {
            user.setPhotoUrl(request.photoUrl().isBlank() ? null : request.photoUrl().trim());
        }
        return toProfile(user);
    }

    @Transactional
    public UserProfileDto recharge(Long userId, RechargeRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        RechargeOrder order = RechargeOrder.builder()
                .user(user)
                .type(OrderType.RECHARGE)
                .amountCoins(request.amountCoins())
                .status(OrderStatus.PAID)
                .createdAt(Instant.now())
                .remark("模拟支付成功")
                .build();
        rechargeOrderRepository.save(order);
        user.setCoinBalance(user.getCoinBalance().add(request.amountCoins()));
        return toProfile(user);
    }

    @Transactional(readOnly = true)
    public List<RechargeRecordDto> rechargeHistory(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return rechargeOrderRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(o -> new RechargeRecordDto(
                        o.getId(),
                        o.getType(),
                        o.getAmountCoins(),
                        o.getStatus(),
                        o.getCreatedAt(),
                        o.getRemark()
                ))
                .toList();
    }

    public UserProfileDto toProfile(User user) {
        var profileOpt = authorProfileRepository.findByUser(user);
        String penName = profileOpt.map(AuthorProfile::getPenName).orElse(null);
        String apStatus = profileOpt.map(p -> p.getStatus().name()).orElse(null);
        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getNickname(),
                user.getSex(),
                user.getPhotoUrl(),
                user.getRole(),
                user.getCoinBalance(),
                penName,
                apStatus
        );
    }
}
