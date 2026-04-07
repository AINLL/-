package com.example.novel.repository;

import com.example.novel.domain.SiteBanner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiteBannerRepository extends JpaRepository<SiteBanner, Long> {
    List<SiteBanner> findAllByEnabledTrueOrderBySortOrderAsc();
}
