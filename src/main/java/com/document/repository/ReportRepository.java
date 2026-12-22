package com.document.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.document.entity.GeneratedReport;

public interface ReportRepository extends JpaRepository<GeneratedReport, Long> {

    List<GeneratedReport> findAllByOrderByGeneratedAtDesc();

    List<GeneratedReport> findByComplaintIdOrderByGeneratedAtDesc(Long complaintId);
}