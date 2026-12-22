package com.document.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.document.dto.DocumentRequest;
import com.document.dto.DocumentResponse;

public interface DocumentService {

    DocumentResponse uploadDocument(DocumentRequest request, MultipartFile file);

    List<DocumentResponse> getDocumentsByComplaintId(Long complaintId);

    byte[] downloadDocument(Long documentId);

    DocumentResponse getDocumentMetadata(Long documentId);

    void deleteDocument(Long documentId);

    List<DocumentResponse> uploadMultipleDocuments(DocumentRequest request, List<org.springframework.web.multipart.MultipartFile> files);
}