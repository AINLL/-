package com.example.novel.service;

import com.example.novel.dto.ExtractedChapterDocumentDto;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class ChapterDocumentService {

    private static final long MAX_BYTES = 10L * 1024 * 1024;

    public ExtractedChapterDocumentDto extract(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文档");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("文档大小不能超过 10MB");
        }
        String name = file.getOriginalFilename();
        String lower = name != null ? name.toLowerCase(Locale.ROOT) : "";
        try {
            if (lower.endsWith(".txt")) {
                String text = new String(file.getBytes(), StandardCharsets.UTF_8);
                return new ExtractedChapterDocumentDto(sanitize(text), fileNameOrDefault(name, ".txt"));
            }
            if (lower.endsWith(".docx")) {
                try (InputStream in = file.getInputStream();
                     XWPFDocument doc = new XWPFDocument(in);
                     XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                    String text = extractor.getText();
                    return new ExtractedChapterDocumentDto(sanitize(text), fileNameOrDefault(name, ".docx"));
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("文档解析失败，请检查是否为 UTF-8 文本或有效 Word 文档");
        }
        throw new IllegalArgumentException("仅支持 .txt（UTF-8）或 .docx 文档，旧版 .doc 请先另存为 .docx");
    }

    private static String fileNameOrDefault(String name, String ext) {
        if (name != null && !name.isBlank()) {
            return name;
        }
        return "chapter" + ext;
    }

    private static String sanitize(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return raw.replace("\u0000", "").strip();
    }
}
