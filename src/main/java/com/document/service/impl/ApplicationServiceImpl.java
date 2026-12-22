package com.document.service.impl;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.document.dto.ApplicationRequest;
import com.document.entity.GeneratedApplication;
import com.document.enums.ReportFormat;
import com.document.generator.ApplicationGenerator;
import com.document.repository.ApplicationRepository;
import com.document.service.ApplicationService;
import com.document.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationGenerator applicationGenerator;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public GeneratedApplication generateApplication(ApplicationRequest request) {
        ReportFormat format = request.getFormat() != null ? request.getFormat() : ReportFormat.PDF;
        String ext = switch (format) {
            case DOCX -> "docx";
            case HTML -> "html";
            case PDF -> "pdf";
        };
        String fileName = "application_" + request.getComplaintId() + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        byte[] content = applicationGenerator.generate(request);
        String storagePath = fileStorageService.storeBytes(content, fileName, "applications");

        GeneratedApplication entity = GeneratedApplication.builder()
                .complaintId(request.getComplaintId())
                .trackingId(request.getTrackingId())
                .language(request.getLanguage() != null ? request.getLanguage().toUpperCase() : "EN")
                .subject(request.getSubject())
                .applicantName(request.getApplicantName())
                .authorityName(request.getAuthorityName())
                .district(request.getDistrict())
                .format(format)
                .fileName(fileName)
                .storagePath(storagePath)
                .build();

        return applicationRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneratedApplication> getByComplaintId(Long complaintId) {
        return applicationRepository.findByComplaintIdOrderByGeneratedAtDesc(complaintId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadApplication(Long applicationId) {
        GeneratedApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NoSuchElementException("Generated application not found: " + applicationId));
        return fileStorageService.loadBytes(app.getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public GeneratedApplication getApplication(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NoSuchElementException("Generated application not found: " + applicationId));
    }

    @Override
    @Transactional
    public List<GeneratedApplication> generateAllApplications(ApplicationRequest request) {
        List<GeneratedApplication> generated = new ArrayList<>();
        List<String> authorities = List.of("Gram Pradhan", "SHO", "ASP", "DSP/CO", "Jansunwai");
        for (String authority : authorities) {
            ApplicationRequest copy = copyRequest(request);
            copy.setAuthorityName(authority);
            copy.setSubject(request.getSubject() + " - " + authority);
            generated.add(generateApplication(copy));
        }
        return generated;
    }

    @Override
    @Transactional
    public GeneratedApplication updateApplication(Long applicationId, ApplicationRequest request) {
        GeneratedApplication app = getApplication(applicationId);
        if (request.getTrackingId() != null) app.setTrackingId(request.getTrackingId());
        if (request.getLanguage() != null) app.setLanguage(request.getLanguage().toUpperCase());
        if (request.getSubject() != null) app.setSubject(request.getSubject());
        if (request.getApplicantName() != null) app.setApplicantName(request.getApplicantName());
        if (request.getAuthorityName() != null) app.setAuthorityName(request.getAuthorityName());
        if (request.getDistrict() != null) app.setDistrict(request.getDistrict());
        if (request.getFormat() != null) app.setFormat(request.getFormat());
        GeneratedApplication saved = applicationRepository.save(app);

        ApplicationRequest regenerated = copyRequest(request);
        regenerated.setComplaintId(app.getComplaintId());
        regenerated.setFormat(app.getFormat());
        byte[] content = applicationGenerator.generate(regenerated);
        String newName = "application_" + app.getComplaintId() + "_" + UUID.randomUUID().toString().substring(0, 8)
                + "." + (app.getFormat() == ReportFormat.DOCX ? "docx" : app.getFormat() == ReportFormat.HTML ? "html" : "pdf");
        String storagePath = fileStorageService.storeBytes(content, newName, "applications");
        saved.setFileName(newName);
        saved.setStoragePath(storagePath);
        return applicationRepository.save(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadApplicationFormat(Long applicationId, ReportFormat format) {
        GeneratedApplication app = getApplication(applicationId);
        if (app.getFormat() == format) {
            return fileStorageService.loadBytes(app.getStoragePath());
        }
        ApplicationRequest request = new ApplicationRequest();
        request.setComplaintId(app.getComplaintId());
        request.setTrackingId(app.getTrackingId());
        request.setLanguage(app.getLanguage());
        request.setSubject(app.getSubject());
        request.setBody(app.getSubject());
        request.setApplicantName(app.getApplicantName());
        request.setAuthorityName(app.getAuthorityName());
        request.setDistrict(app.getDistrict());
        request.setFormat(format);
        return applicationGenerator.generate(request);
    }

    private ApplicationRequest copyRequest(ApplicationRequest source) {
        ApplicationRequest copy = new ApplicationRequest();
        copy.setComplaintId(source.getComplaintId());
        copy.setTrackingId(source.getTrackingId());
        copy.setLanguage(source.getLanguage());
        copy.setSubject(source.getSubject());
        copy.setBody(source.getBody());
        copy.setApplicantName(source.getApplicantName());
        copy.setApplicantPhone(source.getApplicantPhone());
        copy.setAuthorityName(source.getAuthorityName());
        copy.setAuthorityDesignation(source.getAuthorityDesignation());
        copy.setDistrict(source.getDistrict());
        copy.setFormat(source.getFormat());
        return copy;
    }
}