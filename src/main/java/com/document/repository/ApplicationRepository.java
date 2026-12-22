package com.document.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.document.entity.GeneratedApplication;

public interface ApplicationRepository extends JpaRepository<GeneratedApplication, Long> {

    List<GeneratedApplication> findByComplaintIdOrderByGeneratedAtDesc(Long complaintId);
}