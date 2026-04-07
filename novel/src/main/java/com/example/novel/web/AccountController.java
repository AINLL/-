package com.example.novel.web;

import com.example.novel.dto.AuthorApplyRequest;
import com.example.novel.dto.ProfileUpdateRequest;
import com.example.novel.dto.RechargeRecordDto;
import com.example.novel.dto.RechargeRequest;
import com.example.novel.dto.UserProfileDto;
import com.example.novel.security.UserPrincipal;
import com.example.novel.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final UserAccountService userAccountService;

    public AccountController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @PostMapping("/apply-author")
    public ApiResponse<UserProfileDto> applyAuthor(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AuthorApplyRequest request
    ) {
        return ApiResponse.success(userAccountService.applyAuthor(principal.id(), request));
    }

    @PatchMapping("/profile")
    public ApiResponse<UserProfileDto> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProfileUpdateRequest request
    ) {
        return ApiResponse.success(userAccountService.updateProfile(principal.id(), request));
    }

    @PostMapping("/recharge")
    public ApiResponse<UserProfileDto> recharge(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RechargeRequest request
    ) {
        return ApiResponse.success(userAccountService.recharge(principal.id(), request));
    }

    @GetMapping("/recharge-history")
    public ApiResponse<List<RechargeRecordDto>> rechargeHistory(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(userAccountService.rechargeHistory(principal.id()));
    }
}
