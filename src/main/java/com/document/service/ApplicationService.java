package com.document.service;

import java.util.List;

import com.document.dto.ApplicationRequest;
import com.document.entity.GeneratedApplication;

public interface ApplicationService {

    GeneratedApplication generateApplication(ApplicationRequest request);

    List<GeneratedApplication> getByComplaintId(Long complaintId);

    byte[] downloadApplication(Long applicationId);

    GeneratedApplication getApplication(Long applicationId);

    List<GeneratedApplication> generateAllApplications(ApplicationRequest request);

    GeneratedApplication updateApplication(Long applicationId, ApplicationRequest request);

    byte[] downloadApplicationFormat(Long applicationId, com.document.enums.ReportFormat format);
}