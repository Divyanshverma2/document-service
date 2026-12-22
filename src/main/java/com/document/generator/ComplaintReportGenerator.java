package com.document.generator;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;

import com.document.dto.ReportRequest;
import com.document.enums.ReportFormat;
import com.document.template.EscalationReportTemplate;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ComplaintReportGenerator {

    private final EscalationReportTemplate reportTemplate;
    private final PdfGenerator pdfGenerator;
    private final WordGenerator wordGenerator;

    public byte[] generate(ReportRequest request) {
        String text = reportTemplate.renderPlainText(request);
        ReportFormat format = request.getFormat() != null ? request.getFormat() : ReportFormat.PDF;
        return switch (format) {
            case DOCX -> wordGenerator.generateFromText(request.getReportTitle(), text);
            case HTML -> ("<html><body><pre>" + escapeHtml(text) + "</pre></body></html>").getBytes(StandardCharsets.UTF_8);
            case PDF -> pdfGenerator.generateFromText(request.getReportTitle(), text);
        };
    }

    private String escapeHtml(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}