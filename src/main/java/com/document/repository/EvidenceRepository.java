package com.document.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.document.entity.Evidence;

public interface EvidenceRepository extends JpaRepository<Evidence, Long> {

    List<Evidence> findByComplaintIdOrderByUploadedAtDesc(Long complaintId);
}