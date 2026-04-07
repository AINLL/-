package com.example.novel.service;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.NovelStatus;
import com.example.novel.domain.User;
import com.example.novel.dto.ChapterItemDto;
import com.example.novel.dto.NovelCoverUpdateRequest;
import com.example.novel.dto.NovelCreateRequest;
import com.example.novel.dto.NovelDetailDto;
import com.example.novel.dto.NovelSummaryDto;
import com.example.novel.repository.CategoryRepository;
import com.example.novel.repository.ChapterRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.TagRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class NovelService {

    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public NovelService(
            NovelRepository novelRepository,
            ChapterRepository chapterRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            TagRepository tagRepository
    ) {
        this.novelRepository = novelRepository;
        this.chapterRepository = chapterRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public Page<NovelSummaryDto> search(
            Long categoryId,
            String keyword,
            Long minWordCount,
            Long maxWordCount,
            Long tagId,
            NovelStatus novelStatus,
            Pageable pageable
    ) {
        Specification<Novel> spec = NovelSpecifications.approvedCatalog()
                .and(NovelSpecifications.filter(categoryId, keyword, minWordCount, maxWordCount, tagId, novelStatus));
        return novelRepository.findAll(spec, pageable).map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public Page<NovelSummaryDto> ranking(Pageable pageable) {
        Specification<Novel> spec = NovelSpecifications.approvedCatalog();
        Pageable p = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "visitCount"));
        return novelRepository.findAll(spec, p).map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public Page<NovelSummaryDto> recommend(Pageable pageable) {
        Specification<Novel> spec = NovelSpecifications.approvedCatalog();
        Pageable p = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Order.desc("recommendScore"), Sort.Order.desc("updatedAt")));
        return novelRepository.findAll(spec, p).map(this::toSummary);
    }

    @Transactional
    public NovelDetailDto detail(long novelId, boolean incrementVisit) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        if (novel.getAuditStatus() != ContentAuditStatus.APPROVED) {
            throw new IllegalArgumentException("作品不存在或审核中");
        }
        if (incrementVisit) {
            novel.setVisitCount(novel.getVisitCount() + 1);
        }
        List<ChapterItemDto> chapters = chapterRepository
                .findByNovelAndAuditStatusOrderByChapterIndexAsc(novel, ContentAuditStatus.APPROVED)
                .stream()
                .map(this::toChapterItem)
                .toList();
        return toDetail(novel, chapters);
    }

    /** 作家查看自己的作品（含待审核章节） */
    @Transactional(readOnly = true)
    public NovelDetailDto authorDetail(long novelId, long authorUserId) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        if (!novel.getAuthor().getId().equals(authorUserId)) {
            throw new IllegalArgumentException("无权查看该作品");
        }
        List<ChapterItemDto> chapters = chapterRepository.findByNovelOrderByChapterIndexAsc(novel).stream()
                .map(this::toChapterItem)
                .toList();
        return toDetail(novel, chapters);
    }

    @Transactional(readOnly = true)
    public Page<NovelSummaryDto> authorWorks(Long authorId, Pageable pageable) {
        Specification<Novel> spec = (root, query, cb) -> cb.equal(root.get("author").get("id"), authorId);
        return novelRepository.findAll(spec, pageable).map(this::toSummary);
    }

    @Transactional
    public NovelSummaryDto createForAuthor(Long authorUserId, NovelCreateRequest request) {
        User author = userRepository.findById(authorUserId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        var category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("分类不存在"));
        Instant now = Instant.now();
        Novel novel = Novel.builder()
                .title(request.title())
                .author(author)
                .category(category)
                .coverUrl(request.coverUrl())
                .intro(request.intro() != null ? request.intro() : "")
                .status(NovelStatus.SERIALIZING)
                .wordCount(0)
                .visitCount(0)
                .recommendScore(0)
                .auditStatus(ContentAuditStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build();
        if (request.tagIds() != null && !request.tagIds().isEmpty()) {
            var tags = tagRepository.findAllByIdIn(request.tagIds());
            novel.getTags().addAll(tags);
        }
        novelRepository.save(novel);
        return toSummary(novel);
    }

    @Transactional
    public NovelSummaryDto updateCoverForAuthor(long authorUserId, long novelId, NovelCoverUpdateRequest request) {
        Novel novel = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        if (!novel.getAuthor().getId().equals(authorUserId)) {
            throw new IllegalArgumentException("无权修改该作品");
        }
        String raw = request.coverUrl();
        novel.setCoverUrl(raw == null || raw.isBlank() ? null : raw.trim());
        novel.setUpdatedAt(Instant.now());
        novelRepository.save(novel);
        return toSummary(novel);
    }

    private ChapterItemDto toChapterItem(com.example.novel.domain.Chapter ch) {
        return new ChapterItemDto(
                ch.getId(),
                ch.getTitle(),
                ch.getChapterIndex(),
                ch.isVip(),
                ch.getCoinPrice(),
                ch.getPublishAt()
        );
    }

    private List<String> tagNames(Novel n) {
        return n.getTags().stream()
                .map(t -> t.getName())
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private NovelSummaryDto toSummary(Novel n) {
        return new NovelSummaryDto(
                n.getId(),
                n.getTitle(),
                n.getAuthor().getNickname(),
                n.getCategory() != null ? n.getCategory().getId() : null,
                n.getCategory() != null ? n.getCategory().getName() : null,
                n.getCoverUrl(),
                n.getIntro(),
                n.getStatus(),
                n.getAuditStatus(),
                n.getWordCount(),
                n.getVisitCount(),
                n.getRecommendScore(),
                tagNames(n)
        );
    }

    private NovelDetailDto toDetail(Novel n, List<ChapterItemDto> chapters) {
        return new NovelDetailDto(
                n.getId(),
                n.getTitle(),
                n.getAuthor().getNickname(),
                n.getAuthor().getId(),
                n.getCategory() != null ? n.getCategory().getId() : null,
                n.getCategory() != null ? n.getCategory().getName() : null,
                n.getCoverUrl(),
                n.getIntro(),
                n.getStatus(),
                n.getAuditStatus(),
                n.getWordCount(),
                n.getVisitCount(),
                n.getRecommendScore(),
                n.getCreatedAt(),
                n.getUpdatedAt(),
                tagNames(n),
                chapters
        );
    }
}
