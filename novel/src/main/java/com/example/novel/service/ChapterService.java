package com.example.novel.service;

import com.example.novel.domain.Chapter;
import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.Role;
import com.example.novel.dto.ChapterCreateRequest;
import com.example.novel.dto.ChapterItemDto;
import com.example.novel.dto.ChapterReadDto;
import com.example.novel.repository.ChapterRepository;
import com.example.novel.repository.NovelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ChapterService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    public ChapterService(NovelRepository novelRepository, ChapterRepository chapterRepository) {
        this.novelRepository = novelRepository;
        this.chapterRepository = chapterRepository;
    }

    @Transactional(readOnly = true)
    public ChapterReadDto read(long novelId, long chapterId, Long userId, Role role) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        Chapter chapter = chapterRepository.findById(chapterId).orElseThrow(() -> new IllegalArgumentException("章节不存在"));
        if (!chapter.getNovel().getId().equals(novel.getId())) {
            throw new IllegalArgumentException("章节不属于该作品");
        }
        boolean seeAll = canSeeUnapproved(userId, role, novel);
        if (novel.getAuditStatus() != ContentAuditStatus.APPROVED && !seeAll) {
            throw new IllegalArgumentException("作品审核中");
        }
        if (chapter.getAuditStatus() != ContentAuditStatus.APPROVED && !seeAll) {
            throw new IllegalArgumentException("章节审核中，暂不可阅读");
        }

        List<Chapter> ordered = seeAll
                ? chapterRepository.findByNovelOrderByChapterIndexAsc(novel)
                : chapterRepository.findByNovelAndAuditStatusOrderByChapterIndexAsc(novel, ContentAuditStatus.APPROVED);
        Long prev = null;
        Long next = null;
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).getId().equals(chapterId)) {
                if (i > 0) {
                    prev = ordered.get(i - 1).getId();
                }
                if (i < ordered.size() - 1) {
                    next = ordered.get(i + 1).getId();
                }
                break;
            }
        }
        return new ChapterReadDto(
                novel.getId(),
                novel.getTitle(),
                chapter.getId(),
                chapter.getTitle(),
                chapter.getChapterIndex(),
                chapter.getContent(),
                chapter.isVip(),
                prev,
                next
        );
    }

    private static boolean canSeeUnapproved(Long userId, Role role, Novel novel) {
        if (role == Role.ADMIN) {
            return true;
        }
        if (role == Role.AUTHOR && userId != null && novel.getAuthor().getId().equals(userId)) {
            return true;
        }
        return false;
    }

    @Transactional
    public ChapterItemDto addChapter(Long authorUserId, long novelId, ChapterCreateRequest request) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        if (!novel.getAuthor().getId().equals(authorUserId)) {
            throw new IllegalArgumentException("只能为自己的作品添加章节");
        }
        if (chapterRepository.findByNovelAndChapterIndex(novel, request.chapterIndex()).isPresent()) {
            throw new IllegalArgumentException("章节序号已存在");
        }
        Chapter ch = Chapter.builder()
                .novel(novel)
                .title(request.title())
                .chapterIndex(request.chapterIndex())
                .content(request.content() != null ? request.content() : "")
                .vip(request.vip())
                .coinPrice(request.coinPrice())
                .publishAt(Instant.now())
                .auditStatus(ContentAuditStatus.PENDING)
                .build();
        chapterRepository.save(ch);
        long words = request.content() != null ? request.content().length() : 0;
        novel.setWordCount(novel.getWordCount() + words);
        novel.setUpdatedAt(Instant.now());
        return new ChapterItemDto(ch.getId(), ch.getTitle(), ch.getChapterIndex(), ch.isVip(), ch.getCoinPrice(), ch.getPublishAt());
    }
}
