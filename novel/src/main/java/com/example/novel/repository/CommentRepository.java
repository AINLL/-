package com.example.novel.repository;

import com.example.novel.domain.Comment;
import com.example.novel.domain.Novel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            select c from Comment c
            join fetch c.user u
            where c.novel = :novel and c.parent is null
            order by c.createdAt desc
            """)
    List<Comment> findRootsByNovel(@Param("novel") Novel novel);

    @Query("""
            select c from Comment c
            join fetch c.user u
            where c.novel = :novel
            order by c.createdAt asc
            """)
    List<Comment> findAllByNovelForTree(@Param("novel") Novel novel);
}
