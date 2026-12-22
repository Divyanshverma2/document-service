package com.document.generator;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;

import com.document.dto.ApplicationRequest;
import com.document.enums.ReportFormat;
import com.document.template.EnglishApplicationTemplate;
import com.document.template.HindiApplicationTemplate;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ApplicationGenerator {

    private final EnglishApplicationTemplate englishTemplate;
    private final HindiApplicationTemplate hindiTemplate;
    private final PdfGenerator pdfGenerator;
    private final WordGenerator wordGenerator;

    public byte[] generate(ApplicationRequest request) {
        String text = "HI".equalsIgnoreCase(request.getLanguage())
                ? hindiTemplate.renderPlainText(request)
                : englishTemplate.renderPlainText(request);

        ReportFormat format = request.getFormat() != null ? request.getFormat() : ReportFormat.PDF;
        return switch (format) {
            case DOCX -> wordGenerator.generateFromText(request.getSubject(), text);
            case HTML -> ("<html><body><pre>" + escapeHtml(text) + "</pre></body></html>").getBytes(StandardCharsets.UTF_8);
            case PDF -> pdfGenerator.generateFromText(request.getSubject(), text);
        };
    }

    private String escapeHtml(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}