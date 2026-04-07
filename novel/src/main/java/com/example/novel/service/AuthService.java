package com.example.novel.service;

import com.example.novel.domain.Role;
import com.example.novel.domain.User;
import com.example.novel.dto.LoginRequest;
import com.example.novel.dto.RegisterRequest;
import com.example.novel.dto.TokenResponse;
import com.example.novel.dto.UserProfileDto;
import com.example.novel.repository.UserRepository;
import com.example.novel.security.JwtService;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAccountService userAccountService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Lazy UserAccountService userAccountService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userAccountService = userAccountService;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = User.builder()
                .username(request.username())
                .passwordHash(passwordEncoder.encode(request.password()))
                .email(request.email())
                .nickname(request.nickname() != null && !request.nickname().isBlank()
                        ? request.nickname() : request.username())
                .sex(request.sex())
                .role(Role.READER)
                .coinBalance(BigDecimal.ZERO)
                .createdAt(Instant.now())
                .build();
        userRepository.save(user);
        String token = jwtService.createToken(user.getUsername(), user.getId(), user.getRole());
        return new TokenResponse(token);
    }

    public TokenResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        var principal = (com.example.novel.security.UserPrincipal) auth.getPrincipal();
        String token = jwtService.createToken(principal.getUsername(), principal.id(), principal.role());
        return new TokenResponse(token);
    }

    @Transactional(readOnly = true)
    public UserProfileDto profile(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return userAccountService.toProfile(user);
    }
}
