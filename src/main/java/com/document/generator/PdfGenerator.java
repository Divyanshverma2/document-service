package com.document.generator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

@Component
public class PdfGenerator {

    public byte[] generateFromText(String title, String content) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType1Font fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            List<String> lines = wrapLines(content.replaceAll("[^\\x20-\\x7E\\r\\n]", "?"), 88);
            int lineIndex = 0;

            while (lineIndex < lines.size()) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                float y = page.getMediaBox().getHeight() - 56;

                try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                    cs.beginText();
                    cs.setFont(fontBold, 14);
                    cs.newLineAtOffset(50, y);
                    cs.showText(title.replaceAll("[^\\x20-\\x7E]", "?"));
                    cs.endText();

                    y -= 28;
                    cs.setFont(fontRegular, 10.5f);

                    while (lineIndex < lines.size() && y > 56) {
                        cs.beginText();
                        cs.newLineAtOffset(50, y);
                        cs.showText(lines.get(lineIndex));
                        cs.endText();
                        y -= 15;
                        lineIndex++;
                    }
                }
            }

            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate PDF document", e);
        }
    }

    private List<String> wrapLines(String text, int maxChars) {
        List<String> result = new ArrayList<>();
        for (String rawLine : text.split("\\R")) {
            if (rawLine.isEmpty()) {
                result.add("");
                continue;
            }
            int idx = 0;
            while (idx < rawLine.length()) {
                int end = Math.min(idx + maxChars, rawLine.length());
                result.add(rawLine.substring(idx, end));
                idx = end;
            }
        }
        return result;
    }
}