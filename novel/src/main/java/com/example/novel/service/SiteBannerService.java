package com.example.novel.service;

import com.example.novel.domain.SiteBanner;
import com.example.novel.dto.SiteBannerDto;
import com.example.novel.repository.SiteBannerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SiteBannerService {

    private final SiteBannerRepository siteBannerRepository;

    public SiteBannerService(SiteBannerRepository siteBannerRepository) {
        this.siteBannerRepository = siteBannerRepository;
    }

    @Transactional(readOnly = true)
    public List<SiteBannerDto> publicList() {
        return siteBannerRepository.findAllByEnabledTrueOrderBySortOrderAsc().stream()
                .map(SiteBannerService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SiteBannerDto> adminList() {
        return siteBannerRepository.findAll().stream()
                .sorted((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()))
                .map(SiteBannerService::toDto)
                .toList();
    }

    @Transactional
    public SiteBannerDto save(SiteBannerDto dto) {
        SiteBanner b;
        if (dto.id() != null) {
            b = siteBannerRepository.findById(dto.id()).orElseThrow(() -> new IllegalArgumentException("轮播不存在"));
        } else {
            b = new SiteBanner();
        }
        b.setImageUrl(dto.imageUrl());
        b.setLinkUrl(dto.linkUrl());
        b.setTitle(dto.title());
        b.setSortOrder(dto.sortOrder());
        b.setEnabled(dto.enabled());
        siteBannerRepository.save(b);
        return toDto(b);
    }

    @Transactional
    public void delete(long id) {
        siteBannerRepository.deleteById(id);
    }

    private static SiteBannerDto toDto(SiteBanner b) {
        return new SiteBannerDto(b.getId(), b.getImageUrl(), b.getLinkUrl(), b.getTitle(), b.getSortOrder(), b.isEnabled());
    }
}
