package com.mcm.util;

import com.mcm.entity.Campaign;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Sample Files Verification Test")
class SampleFilesParseVerificationTest {

    private final ExcelRecipientParser excelParser = new ExcelRecipientParser();
    private final DocxContentExtractor docxExtractor = new DocxContentExtractor();

    @Test
    @DisplayName("Verify recipients_sample.xlsx parses all rows and formats properly")
    void testSampleExcelFile() throws IOException {
        File file = new File("samples/recipients_sample.xlsx");
        assertTrue(file.exists(), "Sample Excel file must exist");

        Campaign campaign = Campaign.builder().id(99L).name("Verification Campaign").build();
        try (FileInputStream fis = new FileInputStream(file)) {
            ExcelRecipientParser.ParseResult result = excelParser.parseRecipients(fis, campaign);
            assertEquals(12, result.validRecipients().size());
            assertEquals(0, result.duplicatesSkipped());
            assertEquals(0, result.invalidEmailsSkipped());
            assertEquals("mail.mails4mail@gmail.com", result.validRecipients().get(0).getEmail());
            assertEquals("Nikhil", result.validRecipients().get(0).getFirstName());
        }
    }

    @Test
    @DisplayName("Verify campaign_template_sample.docx converts to rich HTML with placeholders")
    void testSampleDocxFile() throws IOException {
        File file = new File("samples/campaign_template_sample.docx");
        assertTrue(file.exists(), "Sample DOCX file must exist");

        try (FileInputStream fis = new FileInputStream(file)) {
            String html = docxExtractor.extractToHtml(fis);
            assertNotNull(html);
            assertTrue(html.contains("{{firstName}}"));
            assertTrue(html.contains("{{lastName}}"));
            assertTrue(html.contains("{{email}}"));
            assertTrue(html.contains("<table"));
            assertTrue(html.contains("Redis 7 Job Queue"));
        }
    }
}
