package com.example.novel.repository;

import com.example.novel.domain.News;
import com.example.novel.domain.NewsStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {
    Page<News> findByStatusOrderByPublishedAtDesc(NewsStatus status, Pageable pageable);
}
