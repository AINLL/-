package com.example.novel.repository;

import com.example.novel.domain.BookshelfEntry;
import com.example.novel.domain.Novel;
import com.example.novel.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookshelfEntryRepository extends JpaRepository<BookshelfEntry, Long> {
    List<BookshelfEntry> findByUserOrderByLastReadAtDesc(User user);

    Optional<BookshelfEntry> findByUserAndNovel(User user, Novel novel);

    long countByNovel(Novel novel);
}
