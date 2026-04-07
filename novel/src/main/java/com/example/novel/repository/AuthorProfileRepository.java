package com.example.novel.repository;

import com.example.novel.domain.AuthorProfile;
import com.example.novel.domain.AuthorProfileStatus;
import com.example.novel.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthorProfileRepository extends JpaRepository<AuthorProfile, Long> {
    Optional<AuthorProfile> findByUser(User user);

    boolean existsByPenNameIgnoreCase(String penName);

    List<AuthorProfile> findAllByStatusOrderByCreatedAtAsc(AuthorProfileStatus status);
}
