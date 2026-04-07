package com.example.novel.service;

import com.example.novel.domain.Novel;
import com.example.novel.dto.AuthorStatsDto;
import com.example.novel.repository.BookshelfEntryRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.NovelTipRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorDashboardService {

    private final NovelRepository novelRepository;
    private final NovelTipRepository novelTipRepository;
    private final BookshelfEntryRepository bookshelfEntryRepository;

    public AuthorDashboardService(
            NovelRepository novelRepository,
            NovelTipRepository novelTipRepository,
            BookshelfEntryRepository bookshelfEntryRepository
    ) {
        this.novelRepository = novelRepository;
        this.novelTipRepository = novelTipRepository;
        this.bookshelfEntryRepository = bookshelfEntryRepository;
    }

    @Transactional(readOnly = true)
    public List<AuthorStatsDto> statsForAuthor(long authorUserId) {
        Specification<Novel> spec = (root, query, cb) -> cb.equal(root.get("author").get("id"), authorUserId);
        List<Novel> novels = novelRepository.findAll(spec);
        return novels.stream()
                .map(n -> new AuthorStatsDto(
                        n.getId(),
                        n.getTitle(),
                        novelTipRepository.countByNovel(n),
                        novelTipRepository.sumAmountByNovel(n),
                        bookshelfEntryRepository.countByNovel(n)
                ))
                .toList();
    }
}
