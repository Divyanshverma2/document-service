package com.document.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.document.dto.EvidenceRequest;
import com.document.entity.Evidence;

public interface EvidenceService {

    Evidence uploadEvidence(EvidenceRequest request, MultipartFile file);

    List<Evidence> getEvidenceByComplaintId(Long complaintId);

    byte[] downloadEvidence(Long evidenceId);
}