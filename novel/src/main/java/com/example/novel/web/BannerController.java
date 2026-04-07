package com.example.novel.web;

import com.example.novel.dto.SiteBannerDto;
import com.example.novel.service.SiteBannerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/banners")
public class BannerController {

    private final SiteBannerService siteBannerService;

    public BannerController(SiteBannerService siteBannerService) {
        this.siteBannerService = siteBannerService;
    }

    @GetMapping
    public ApiResponse<List<SiteBannerDto>> list() {
        return ApiResponse.success(siteBannerService.publicList());
    }
}
