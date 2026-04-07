package com.example.novel.web;

import com.example.novel.dto.NewsDetailDto;
import com.example.novel.dto.NewsSummaryDto;
import com.example.novel.service.NewsService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping
    public ApiResponse<PageResponse<NewsSummaryDto>> list(@PageableDefault(size = 10) Pageable pageable) {
        return ApiResponse.success(PageResponse.from(newsService.published(pageable)));
    }

    @GetMapping("/{id}")
    public ApiResponse<NewsDetailDto> detail(@PathVariable long id) {
        return ApiResponse.success(newsService.detail(id));
    }
}
