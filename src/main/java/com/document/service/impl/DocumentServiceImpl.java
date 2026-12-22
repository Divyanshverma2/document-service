package com.document.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.document.dto.DocumentRequest;
import com.document.dto.DocumentResponse;
import com.document.entity.Document;
import com.document.repository.DocumentRepository;
import com.document.service.DocumentService;
import com.document.service.FileStorageService;
import com.document.util.FileValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService, FileStorageService {

    @Value("${app.storage.base-dir:./storage/upgrievance-docs}")
    private String baseDir;

    @Value("${app.storage.max-file-bytes:26214400}")
    private long maxFileBytes;

    private final FileValidator fileValidator;
    private final DocumentRepository documentRepository;

    @Override
    public String storeFile(MultipartFile file, String subFolder) {
        fileValidator.validate(file, maxFileBytes);
        String ext = fileValidator.getExtension(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        Path targetDir = Paths.get(baseDir).toAbsolutePath().normalize().resolve(subFolder);
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(storedName);
            file.transferTo(targetFile.toFile());
            return subFolder + "/" + storedName;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file", e);
        }
    }

    @Override
    public String storeBytes(byte[] content, String fileName, String subFolder) {
        Path targetDir = Paths.get(baseDir).toAbsolutePath().normalize().resolve(subFolder);
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(fileName);
            Files.write(targetFile, content);
            return subFolder + "/" + fileName;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write generated file", e);
        }
    }

    @Override
    public byte[] loadBytes(String storagePath) {
        try {
            return Files.readAllBytes(resolvePath(storagePath));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read file: " + storagePath, e);
        }
    }

    @Override
    public Path resolvePath(String storagePath) {
        Path root = Paths.get(baseDir).toAbsolutePath().normalize();
        Path resolved = root.resolve(storagePath).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("Invalid storage path");
        }
        return resolved;
    }

    @Override
    public void deleteFile(String storagePath) {
        try {
            Files.deleteIfExists(resolvePath(storagePath));
        } catch (IOException ignored) {
        }
    }

    @Override
    @Transactional
    public DocumentResponse uploadDocument(DocumentRequest request, MultipartFile file) {
        String storagePath = storeFile(file, "documents");
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";

        Document doc = Document.builder()
                .complaintId(request.getComplaintId())
                .trackingId(request.getTrackingId())
                .fileName(originalName)
                .storagePath(storagePath)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .documentType(fileValidator.resolveDocumentType(originalName))
                .category(request.getCategory())
                .uploadedBy(request.getUploadedBy() != null ? request.getUploadedBy() : "CITIZEN")
                .build();

        return toResponse(documentRepository.save(doc));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByComplaintId(Long complaintId) {
        return documentRepository.findByComplaintIdOrderByUploadedAtDesc(complaintId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadDocument(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + documentId));
        return loadBytes(doc.getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentMetadata(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + documentId));
        return toResponse(doc);
    }

    @Override
    @Transactional
    public void deleteDocument(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new NoSuchElementException("Document not found: " + documentId));
        deleteFile(doc.getStoragePath());
        documentRepository.delete(doc);
    }

    @Override
    @Transactional
    public List<DocumentResponse> uploadMultipleDocuments(
            DocumentRequest request, List<MultipartFile> files) {
        List<DocumentResponse> uploaded = new ArrayList<>();
        for (MultipartFile file : files) {
            uploaded.add(uploadDocument(request, file));
        }
        return uploaded;
    }

    private DocumentResponse toResponse(Document d) {
        return DocumentResponse.builder()
                .id(d.getId())
                .complaintId(d.getComplaintId())
                .trackingId(d.getTrackingId())
                .fileName(d.getFileName())
                .contentType(d.getContentType())
                .fileSize(d.getFileSize())
                .documentType(d.getDocumentType())
                .category(d.getCategory())
                .uploadedBy(d.getUploadedBy())
                .uploadedAt(d.getUploadedAt())
                .build();
    }
}