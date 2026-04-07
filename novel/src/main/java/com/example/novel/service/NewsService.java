package com.example.novel.service;

import com.example.novel.domain.News;
import com.example.novel.domain.NewsStatus;
import com.example.novel.dto.NewsDetailDto;
import com.example.novel.dto.NewsSummaryDto;
import com.example.novel.repository.NewsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @Transactional(readOnly = true)
    public Page<NewsSummaryDto> published(Pageable pageable) {
        return newsRepository.findByStatusOrderByPublishedAtDesc(NewsStatus.PUBLISHED, pageable)
                .map(n -> new NewsSummaryDto(n.getId(), n.getTitle(), n.getSummary(), n.getPublishedAt()));
    }

    @Transactional(readOnly = true)
    public NewsDetailDto detail(long id) {
        News n = newsRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("新闻不存在"));
        if (n.getStatus() != NewsStatus.PUBLISHED) {
            throw new IllegalArgumentException("新闻未发布");
        }
        return new NewsDetailDto(n.getId(), n.getTitle(), n.getSummary(), n.getContent(), n.getPublishedAt());
    }
}
