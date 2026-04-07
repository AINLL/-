package com.example.novel.dto;

public record ChapterReadDto(
        Long novelId,
        String novelTitle,
        Long chapterId,
        String chapterTitle,
        int chapterIndex,
        String content,
        boolean vip,
        Long prevChapterId,
        Long nextChapterId
) {
}
