package com.document.dto;

import java.time.LocalDateTime;

import com.document.enums.DocumentCategory;
import com.document.enums.DocumentType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentResponse {

    private Long id;
    private Long complaintId;
    private String trackingId;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private DocumentType documentType;
    private DocumentCategory category;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
}