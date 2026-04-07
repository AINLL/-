package com.example.novel.web;

import com.example.novel.dto.AdminDashboardDto;
import com.example.novel.dto.PendingAuthorDto;
import com.example.novel.dto.PendingChapterDto;
import com.example.novel.dto.PendingNovelDto;
import com.example.novel.dto.SiteBannerDto;
import com.example.novel.service.AdminService;
import com.example.novel.service.SiteBannerService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final SiteBannerService siteBannerService;

    public AdminController(AdminService adminService, SiteBannerService siteBannerService) {
        this.adminService = adminService;
        this.siteBannerService = siteBannerService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardDto> dashboard() {
        return ApiResponse.success(adminService.dashboard());
    }

    @GetMapping("/pending/novels")
    public ApiResponse<List<PendingNovelDto>> pendingNovels() {
        return ApiResponse.success(adminService.pendingNovels());
    }

    @PostMapping("/pending/novels/{id}/approve")
    public ApiResponse<Void> approveNovel(@PathVariable long id) {
        adminService.approveNovel(id);
        return ApiResponse.success();
    }

    @PostMapping("/pending/novels/{id}/reject")
    public ApiResponse<Void> rejectNovel(@PathVariable long id) {
        adminService.rejectNovel(id);
        return ApiResponse.success();
    }

    @GetMapping("/pending/chapters")
    public ApiResponse<List<PendingChapterDto>> pendingChapters() {
        return ApiResponse.success(adminService.pendingChapters());
    }

    @PostMapping("/pending/chapters/{id}/approve")
    public ApiResponse<Void> approveChapter(@PathVariable long id) {
        adminService.approveChapter(id);
        return ApiResponse.success();
    }

    @PostMapping("/pending/chapters/{id}/reject")
    public ApiResponse<Void> rejectChapter(@PathVariable long id) {
        adminService.rejectChapter(id);
        return ApiResponse.success();
    }

    @GetMapping("/pending/authors")
    public ApiResponse<List<PendingAuthorDto>> pendingAuthors() {
        return ApiResponse.success(adminService.pendingAuthors());
    }

    @PostMapping("/pending/authors/{id}/approve")
    public ApiResponse<Void> approveAuthor(@PathVariable long id) {
        adminService.approveAuthor(id);
        return ApiResponse.success();
    }

    @PostMapping("/pending/authors/{id}/reject")
    public ApiResponse<Void> rejectAuthor(@PathVariable long id) {
        adminService.rejectAuthor(id);
        return ApiResponse.success();
    }

    @GetMapping("/banners")
    public ApiResponse<List<SiteBannerDto>> adminBanners() {
        return ApiResponse.success(siteBannerService.adminList());
    }

    @PostMapping("/banners")
    public ApiResponse<SiteBannerDto> saveBanner(@Valid @RequestBody SiteBannerDto body) {
        return ApiResponse.success(siteBannerService.save(body));
    }

    @DeleteMapping("/banners/{id}")
    public ApiResponse<Void> deleteBanner(@PathVariable long id) {
        siteBannerService.delete(id);
        return ApiResponse.success();
    }
}
