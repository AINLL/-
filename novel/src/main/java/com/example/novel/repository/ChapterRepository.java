package com.example.novel.repository;

import com.example.novel.domain.Chapter;
import com.example.novel.domain.Novel;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.novel.domain.ContentAuditStatus;

import java.util.List;
import java.util.Optional;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByNovelOrderByChapterIndexAsc(Novel novel);

    List<Chapter> findByNovelAndAuditStatusOrderByChapterIndexAsc(Novel novel, ContentAuditStatus auditStatus);

    Optional<Chapter> findByNovelAndChapterIndex(Novel novel, int chapterIndex);

    long countByNovel(Novel novel);
}
