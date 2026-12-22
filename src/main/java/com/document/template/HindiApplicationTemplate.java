package com.document.template;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.document.dto.ApplicationRequest;

@Component
public class HindiApplicationTemplate {

    public String renderPlainText(ApplicationRequest req) {
        String tracking = req.getTrackingId() != null ? req.getTrackingId() : "COMPLAINT-" + req.getComplaintId();
        String designation = req.getAuthorityDesignation() != null ? req.getAuthorityDesignation() : "Grievance Officer";
        return """
                UP PUBLIC GRIEVANCE REDRESSAL APPLICATION (HINDI EDITION)
                Date: %s | Reference ID: %s

                To,
                %s (%s)
                District: %s

                Subject: %s

                %s

                Applicant Details:
                Name: %s
                Phone: %s
                District: %s

                Submitted by,
                %s
                """.formatted(
                LocalDate.now(),
                tracking,
                req.getAuthorityName(),
                designation,
                req.getDistrict(),
                req.getSubject(),
                req.getBody(),
                req.getApplicantName(),
                req.getApplicantPhone() != null ? req.getApplicantPhone() : "N/A",
                req.getDistrict(),
                req.getApplicantName()
        );
    }
}