package com.mcm.util;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DocxContentExtractor Unit Tests")
class DocxContentExtractorTest {

    private final DocxContentExtractor extractor = new DocxContentExtractor();

    @Test
    @DisplayName("Should extract paragraphs, bold, and italic text into HTML")
    void testExtractToHtml() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph p1 = document.createParagraph();
            XWPFRun r1 = p1.createRun();
            r1.setText("Hello ");
            XWPFRun r2 = p1.createRun();
            r2.setText("World");
            r2.setBold(true);

            XWPFParagraph p2 = document.createParagraph();
            XWPFRun r3 = p2.createRun();
            r3.setText("This is an italic reminder.");
            r3.setItalic(true);

            document.write(baos);
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        String html = extractor.extractToHtml(bais);

        assertNotNull(html);
        assertTrue(html.contains("<strong>World</strong>"));
        assertTrue(html.contains("<em>This is an italic reminder.</em>"));
        assertTrue(html.contains("mcm-email-body"));
    }
}
