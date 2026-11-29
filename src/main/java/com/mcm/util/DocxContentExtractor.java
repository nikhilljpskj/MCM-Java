package com.mcm.util;

import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * Utility to parse DOCX templates and convert paragraph formatting into clean HTML.
 */
@Component
public class DocxContentExtractor {

    private static final Logger log = LoggerFactory.getLogger(DocxContentExtractor.class);

    public String extractToHtml(InputStream docxInputStream) {
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"mcm-email-body\" style=\"font-family: Arial, sans-serif; font-size: 14px; line-height: 1.6; color: #333333;\">\n");

        try (XWPFDocument document = new XWPFDocument(docxInputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();

            for (XWPFParagraph paragraph : paragraphs) {
                String text = paragraph.getText().trim();
                if (text.isEmpty()) {
                    html.append("  <p style=\"margin-bottom: 12px;\">&nbsp;</p>\n");
                    continue;
                }

                String style = paragraph.getStyle();
                boolean isHeading1 = style != null && style.toLowerCase().contains("heading 1");
                boolean isHeading2 = style != null && style.toLowerCase().contains("heading 2");

                if (isHeading1) {
                    html.append("  <h1 style=\"color: #1a365d; margin-top: 16px; margin-bottom: 8px; font-size: 22px;\">");
                    renderRuns(paragraph.getRuns(), html);
                    html.append("</h1>\n");
                } else if (isHeading2) {
                    html.append("  <h2 style=\"color: #2b6cb0; margin-top: 14px; margin-bottom: 6px; font-size: 18px;\">");
                    renderRuns(paragraph.getRuns(), html);
                    html.append("</h2>\n");
                } else {
                    html.append("  <p style=\"margin-bottom: 12px;\">");
                    renderRuns(paragraph.getRuns(), html);
                    html.append("</p>\n");
                }
            }

            // Extract tables if present
            for (XWPFTable table : document.getTables()) {
                html.append("  <table border=\"1\" cellpadding=\"6\" cellspacing=\"0\" style=\"border-collapse: collapse; width: 100%; margin: 16px 0; border: 1px solid #e2e8f0;\">\n");
                for (XWPFTableRow row : table.getRows()) {
                    html.append("    <tr>\n");
                    for (XWPFTableCell cell : row.getTableCells()) {
                        html.append("      <td style=\"padding: 8px; border: 1px solid #cbd5e0;\">")
                            .append(escapeHtml(cell.getText()))
                            .append("</td>\n");
                    }
                    html.append("    </tr>\n");
                }
                html.append("  </table>\n");
            }

        } catch (Exception e) {
            log.error("Failed to parse DOCX document: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Invalid DOCX file or unable to extract contents: " + e.getMessage(), e);
        }

        html.append("</div>");
        return html.toString();
    }

    private void renderRuns(List<XWPFRun> runs, StringBuilder html) {
        for (XWPFRun run : runs) {
            String text = run.getText(0);
            if (text == null) continue;

            boolean isBold = run.isBold();
            boolean isItalic = run.isItalic();

            if (isBold) html.append("<strong>");
            if (isItalic) html.append("<em>");

            html.append(escapeHtml(text));

            if (isItalic) html.append("</em>");
            if (isBold) html.append("</strong>");
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
