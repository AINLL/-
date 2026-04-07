package com.example.novel.repository;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NovelRepository extends JpaRepository<Novel, Long>, JpaSpecificationExecutor<Novel> {

    boolean existsByTitle(String title);

    Page<Novel> findByAuthor_Id(Long authorId, Pageable pageable);

    long countByAuthor_IdAndAuditStatus(Long authorId, ContentAuditStatus auditStatus);

    Page<Novel> findByAuditStatus(ContentAuditStatus status, Pageable pageable);
}
