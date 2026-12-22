package com.document.template;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.document.dto.ApplicationRequest;

@Component
public class EnglishApplicationTemplate {

    public String renderPlainText(ApplicationRequest req) {
        String tracking = req.getTrackingId() != null ? req.getTrackingId() : "COMPLAINT-" + req.getComplaintId();
        String designation = req.getAuthorityDesignation() != null ? req.getAuthorityDesignation() : "Grievance Officer";
        return """
                UTTAR PRADESH PUBLIC GRIEVANCE REDRESSAL APPLICATION
                Date: %s | Reference ID: %s

                To,
                %s (%s)
                District: %s

                Subject: %s

                Respected Sir/Madam,

                %s

                Applicant Details:
                Name: %s
                Phone: %s
                District: %s

                Yours faithfully,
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