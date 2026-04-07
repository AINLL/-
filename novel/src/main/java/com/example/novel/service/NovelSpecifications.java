package com.example.novel.service;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.NovelStatus;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class NovelSpecifications {

    private NovelSpecifications() {
    }

    public static Specification<Novel> approvedCatalog() {
        return (root, query, cb) -> cb.equal(root.get("auditStatus"), ContentAuditStatus.APPROVED);
    }

    public static Specification<Novel> filter(
            Long categoryId,
            String keyword,
            Long minWordCount,
            Long maxWordCount,
            Long tagId,
            NovelStatus novelStatus
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.join("category", JoinType.LEFT).get("id"), categoryId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                var titlePred = cb.like(cb.lower(root.get("title")), pattern);
                var authorJoin = root.join("author", JoinType.INNER);
                var nickPred = cb.like(cb.lower(authorJoin.get("nickname")), pattern);
                predicates.add(cb.or(titlePred, nickPred));
            }
            if (minWordCount != null) {
                predicates.add(cb.ge(root.get("wordCount"), minWordCount));
            }
            if (maxWordCount != null) {
                predicates.add(cb.le(root.get("wordCount"), maxWordCount));
            }
            if (tagId != null) {
                var tagJoin = root.join("tags", JoinType.INNER);
                predicates.add(cb.equal(tagJoin.get("id"), tagId));
            }
            if (novelStatus != null) {
                predicates.add(cb.equal(root.get("status"), novelStatus));
            }
            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}
