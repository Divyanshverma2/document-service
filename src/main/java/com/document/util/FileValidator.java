package com.document.util;

import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.document.enums.DocumentType;

@Component
public class FileValidator {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "jpg", "jpeg", "png", "webp", "txt");

    public void validate(MultipartFile file, long maxBytes) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        if (file.getSize() > maxBytes) {
            throw new IllegalArgumentException("File size exceeds maximum allowed limit");
        }
        String cleanName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        if (cleanName.contains("..")) {
            throw new IllegalArgumentException("Invalid file path");
        }
        String ext = getExtension(cleanName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Unsupported file extension: " + ext);
        }
    }

    public String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    public DocumentType resolveDocumentType(String filename) {
        String ext = getExtension(filename);
        return switch (ext) {
            case "pdf" -> DocumentType.PDF;
            case "doc", "docx" -> DocumentType.DOCX;
            case "jpg", "jpeg", "png", "webp" -> DocumentType.IMAGE;
            default -> DocumentType.OTHER;
        };
    }
}