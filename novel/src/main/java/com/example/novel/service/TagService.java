package com.example.novel.service;

import com.example.novel.dto.TagDto;
import com.example.novel.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<TagDto> listAll() {
        return tagRepository.findAllByOrderByNameAsc().stream()
                .map(t -> new TagDto(t.getId(), t.getName()))
                .toList();
    }
}
