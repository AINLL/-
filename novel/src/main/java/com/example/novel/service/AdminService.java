package com.example.novel.service;

import com.example.novel.domain.AuthorProfile;
import com.example.novel.domain.AuthorProfileStatus;
import com.example.novel.domain.Chapter;
import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.Role;
import com.example.novel.domain.User;
import com.example.novel.dto.AdminDashboardDto;
import com.example.novel.dto.PendingAuthorDto;
import com.example.novel.dto.PendingChapterDto;
import com.example.novel.dto.PendingNovelDto;
import com.example.novel.repository.AuthorProfileRepository;
import com.example.novel.repository.ChapterRepository;
import com.example.novel.repository.NewsRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final NewsRepository newsRepository;
    private final AuthorProfileRepository authorProfileRepository;

    public AdminService(
            UserRepository userRepository,
            NovelRepository novelRepository,
            ChapterRepository chapterRepository,
            NewsRepository newsRepository,
            AuthorProfileRepository authorProfileRepository
    ) {
        this.userRepository = userRepository;
        this.novelRepository = novelRepository;
        this.chapterRepository = chapterRepository;
        this.newsRepository = newsRepository;
        this.authorProfileRepository = authorProfileRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto dashboard() {
        return new AdminDashboardDto(
                userRepository.count(),
                novelRepository.count(),
                chapterRepository.count(),
                newsRepository.count()
        );
    }

    @Transactional(readOnly = true)
    public List<PendingNovelDto> pendingNovels() {
        return novelRepository.findAll().stream()
                .filter(n -> n.getAuditStatus() == ContentAuditStatus.PENDING)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(n -> new PendingNovelDto(
                        n.getId(),
                        n.getTitle(),
                        n.getAuthor().getId(),
                        n.getAuthor().getNickname(),
                        n.getStatus(),
                        n.getAuditStatus(),
                        n.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void approveNovel(long novelId) {
        Novel n = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        n.setAuditStatus(ContentAuditStatus.APPROVED);
        n.setUpdatedAt(java.time.Instant.now());
    }

    @Transactional
    public void rejectNovel(long novelId) {
        Novel n = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        n.setAuditStatus(ContentAuditStatus.REJECTED);
        n.setUpdatedAt(java.time.Instant.now());
    }

    @Transactional(readOnly = true)
    public List<PendingChapterDto> pendingChapters() {
        return chapterRepository.findAll().stream()
                .filter(ch -> ch.getAuditStatus() == ContentAuditStatus.PENDING)
                .sorted((a, b) -> b.getPublishAt().compareTo(a.getPublishAt()))
                .map(ch -> new PendingChapterDto(
                        ch.getId(),
                        ch.getNovel().getId(),
                        ch.getNovel().getTitle(),
                        ch.getTitle(),
                        ch.getChapterIndex(),
                        ch.getAuditStatus(),
                        ch.getPublishAt()
                ))
                .toList();
    }

    @Transactional
    public void approveChapter(long chapterId) {
        Chapter ch = chapterRepository.findById(chapterId).orElseThrow(() -> new IllegalArgumentException("章节不存在"));
        ch.setAuditStatus(ContentAuditStatus.APPROVED);
        Novel novel = ch.getNovel();
        novel.setUpdatedAt(java.time.Instant.now());
    }

    @Transactional
    public void rejectChapter(long chapterId) {
        Chapter ch = chapterRepository.findById(chapterId).orElseThrow(() -> new IllegalArgumentException("章节不存在"));
        ch.setAuditStatus(ContentAuditStatus.REJECTED);
    }

    @Transactional(readOnly = true)
    public List<PendingAuthorDto> pendingAuthors() {
        return authorProfileRepository.findAllByStatusOrderByCreatedAtAsc(AuthorProfileStatus.PENDING).stream()
                .map(p -> new PendingAuthorDto(
                        p.getId(),
                        p.getUser().getId(),
                        p.getUser().getUsername(),
                        p.getPenName(),
                        p.getStatus(),
                        p.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public void approveAuthor(long profileId) {
        AuthorProfile p = authorProfileRepository.findById(profileId)
                .orElseThrow(() -> new IllegalArgumentException("申请不存在"));
        if (p.getStatus() != AuthorProfileStatus.PENDING) {
            throw new IllegalArgumentException("该申请不在待审核状态");
        }
        p.setStatus(AuthorProfileStatus.ACTIVE);
        User user = p.getUser();
        user.setRole(Role.AUTHOR);
        user.setNickname(p.getPenName());
    }

    @Transactional
    public void rejectAuthor(long profileId) {
        AuthorProfile p = authorProfileRepository.findById(profileId)
                .orElseThrow(() -> new IllegalArgumentException("申请不存在"));
        if (p.getStatus() != AuthorProfileStatus.PENDING) {
            throw new IllegalArgumentException("该申请不在待审核状态");
        }
        p.setStatus(AuthorProfileStatus.REJECTED);
    }
}
