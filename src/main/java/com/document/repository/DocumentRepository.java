package com.document.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.document.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByComplaintIdOrderByUploadedAtDesc(Long complaintId);

    List<Document> findByTrackingIdOrderByUploadedAtDesc(String trackingId);
}