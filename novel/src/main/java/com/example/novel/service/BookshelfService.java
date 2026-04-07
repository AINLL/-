package com.example.novel.service;

import com.example.novel.domain.BookshelfEntry;
import com.example.novel.domain.Chapter;
import com.example.novel.domain.Novel;
import com.example.novel.domain.User;
import com.example.novel.dto.BookshelfItemDto;
import com.example.novel.repository.BookshelfEntryRepository;
import com.example.novel.repository.ChapterRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BookshelfService {

    private final BookshelfEntryRepository bookshelfEntryRepository;
    private final UserRepository userRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;

    public BookshelfService(
            BookshelfEntryRepository bookshelfEntryRepository,
            UserRepository userRepository,
            NovelRepository novelRepository,
            ChapterRepository chapterRepository
    ) {
        this.bookshelfEntryRepository = bookshelfEntryRepository;
        this.userRepository = userRepository;
        this.novelRepository = novelRepository;
        this.chapterRepository = chapterRepository;
    }

    @Transactional(readOnly = true)
    public List<BookshelfItemDto> list(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return bookshelfEntryRepository.findByUserOrderByLastReadAtDesc(user).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void add(Long userId, long novelId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Novel n = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        Instant now = Instant.now();
        bookshelfEntryRepository.findByUserAndNovel(u, n).orElseGet(() ->
                bookshelfEntryRepository.save(BookshelfEntry.builder()
                        .user(u)
                        .novel(n)
                        .lastChapter(null)
                        .createdAt(now)
                        .lastReadAt(now)
                        .build())
        );
    }

    @Transactional
    public void remove(Long userId, long novelId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Novel n = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        bookshelfEntryRepository.findByUserAndNovel(u, n).ifPresent(bookshelfEntryRepository::delete);
    }

    @Transactional
    public void recordProgress(Long userId, long novelId, long chapterId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Novel n = novelRepository.findById(novelId).orElseThrow(() -> new IllegalArgumentException("作品不存在"));
        Chapter ch = chapterRepository.findById(chapterId).orElseThrow(() -> new IllegalArgumentException("章节不存在"));
        if (!ch.getNovel().getId().equals(n.getId())) {
            throw new IllegalArgumentException("章节不属于该作品");
        }
        Instant now = Instant.now();
        BookshelfEntry entry = bookshelfEntryRepository.findByUserAndNovel(u, n).orElseGet(() ->
                BookshelfEntry.builder()
                        .user(u)
                        .novel(n)
                        .createdAt(now)
                        .build());
        entry.setLastChapter(ch);
        entry.setLastReadAt(now);
        bookshelfEntryRepository.save(entry);
    }

    private BookshelfItemDto toDto(BookshelfEntry e) {
        Novel n = e.getNovel();
        Chapter lc = e.getLastChapter();
        return new BookshelfItemDto(
                e.getId(),
                n.getId(),
                n.getTitle(),
                n.getCoverUrl(),
                lc != null ? lc.getId() : null,
                lc != null ? lc.getTitle() : null,
                e.getLastReadAt(),
                e.getCreatedAt()
        );
    }
}
