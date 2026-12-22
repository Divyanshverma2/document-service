package com.document.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.document.dto.ReportRequest;
import com.document.entity.GeneratedReport;
import com.document.enums.ReportFormat;
import com.document.generator.ComplaintReportGenerator;
import com.document.repository.ReportRepository;
import com.document.service.FileStorageService;
import com.document.service.ReportService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ComplaintReportGenerator reportGenerator;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public GeneratedReport generateReport(ReportRequest request) {
        ReportFormat format = request.getFormat() != null ? request.getFormat() : ReportFormat.PDF;
        String ext = switch (format) {
            case DOCX -> "docx";
            case HTML -> "html";
            case PDF -> "pdf";
        };
        String fileName = "report_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        byte[] content = reportGenerator.generate(request);
        String storagePath = fileStorageService.storeBytes(content, fileName, "reports");

        GeneratedReport report = GeneratedReport.builder()
                .complaintId(request.getComplaintId())
                .reportTitle(request.getReportTitle())
                .district(request.getDistrict())
                .departmentName(request.getDepartmentName())
                .format(format)
                .totalComplaints(request.getTotalComplaints() != null ? request.getTotalComplaints() : 0)
                .escalatedCount(request.getEscalatedCount() != null ? request.getEscalatedCount() : 0)
                .resolvedCount(request.getResolvedCount() != null ? request.getResolvedCount() : 0)
                .fileName(fileName)
                .storagePath(storagePath)
                .build();

        return reportRepository.save(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneratedReport> getAllReports() {
        return reportRepository.findAllByOrderByGeneratedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReport(Long reportId) {
        GeneratedReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NoSuchElementException("Generated report not found: " + reportId));
        return fileStorageService.loadBytes(report.getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public GeneratedReport getReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new NoSuchElementException("Generated report not found: " + reportId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneratedReport> getReportsByComplaintId(Long complaintId) {
        return reportRepository.findByComplaintIdOrderByGeneratedAtDesc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReportFormat(Long reportId, ReportFormat format) {
        GeneratedReport report = getReport(reportId);
        if (report.getFormat() == format) {
            return fileStorageService.loadBytes(report.getStoragePath());
        }
        ReportRequest request = new ReportRequest();
        request.setComplaintId(report.getComplaintId());
        request.setReportTitle(report.getReportTitle());
        request.setDistrict(report.getDistrict());
        request.setDepartmentName(report.getDepartmentName());
        request.setFormat(format);
        request.setTotalComplaints(report.getTotalComplaints());
        request.setEscalatedCount(report.getEscalatedCount());
        request.setResolvedCount(report.getResolvedCount());
        return reportGenerator.generate(request);
    }
}