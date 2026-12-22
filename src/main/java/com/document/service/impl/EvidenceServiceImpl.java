package com.document.service.impl;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.document.dto.EvidenceRequest;
import com.document.entity.Evidence;
import com.document.repository.EvidenceRepository;
import com.document.service.EvidenceService;
import com.document.service.FileStorageService;
import com.document.util.FileValidator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EvidenceServiceImpl implements EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final FileStorageService fileStorageService;
    private final FileValidator fileValidator;

    @Override
    @Transactional
    public Evidence uploadEvidence(EvidenceRequest request, MultipartFile file) {
        String storagePath = fileStorageService.storeFile(file, "evidence");
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "evidence";

        Evidence evidence = Evidence.builder()
                .complaintId(request.getComplaintId())
                .trackingId(request.getTrackingId())
                .title(request.getTitle())
                .description(request.getDescription())
                .locationCaptured(request.getLocationCaptured())
                .fileName(originalName)
                .storagePath(storagePath)
                .mediaType(fileValidator.resolveDocumentType(originalName))
                .fileSize(file.getSize())
                .capturedBy(request.getCapturedBy() != null ? request.getCapturedBy() : "CITIZEN")
                .build();

        return evidenceRepository.save(evidence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Evidence> getEvidenceByComplaintId(Long complaintId) {
        return evidenceRepository.findByComplaintIdOrderByUploadedAtDesc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadEvidence(Long evidenceId) {
        Evidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new NoSuchElementException("Evidence not found: " + evidenceId));
        return fileStorageService.loadBytes(evidence.getStoragePath());
    }
}