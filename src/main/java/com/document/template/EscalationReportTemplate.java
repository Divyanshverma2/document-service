package com.document.template;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.document.dto.ReportRequest;

@Component
public class EscalationReportTemplate {

    public String renderPlainText(ReportRequest req) {
        return """
                UTTAR PRADESH GRIEVANCE ESCALATION & SLA REPORT
                Generated At: %s
                Report Title: %s
                District: %s
                Department: %s

                Summary Metrics:
                - Total Complaints: %d
                - Escalated Cases: %d
                - Resolved Cases: %d

                Notes:
                %s
                """.formatted(
                LocalDateTime.now(),
                req.getReportTitle(),
                req.getDistrict() != null ? req.getDistrict() : "ALL DISTRICTS",
                req.getDepartmentName() != null ? req.getDepartmentName() : "ALL DEPARTMENTS",
                req.getTotalComplaints() != null ? req.getTotalComplaints() : 0,
                req.getEscalatedCount() != null ? req.getEscalatedCount() : 0,
                req.getResolvedCount() != null ? req.getResolvedCount() : 0,
                req.getSummaryNotes() != null ? req.getSummaryNotes() : "Standard SLA monitoring report."
        );
    }
}