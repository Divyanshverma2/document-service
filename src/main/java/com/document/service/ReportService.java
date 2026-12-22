package com.document.service;

import java.util.List;

import com.document.dto.ReportRequest;
import com.document.entity.GeneratedReport;

public interface ReportService {

    GeneratedReport generateReport(ReportRequest request);

    List<GeneratedReport> getAllReports();

    byte[] downloadReport(Long reportId);

    GeneratedReport getReport(Long reportId);

    List<GeneratedReport> getReportsByComplaintId(Long complaintId);

    byte[] downloadReportFormat(Long reportId, com.document.enums.ReportFormat format);
}