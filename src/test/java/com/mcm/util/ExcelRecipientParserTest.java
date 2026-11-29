package com.mcm.util;

import com.mcm.entity.Campaign;
import com.mcm.entity.Recipient;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ExcelRecipientParser Unit Tests")
class ExcelRecipientParserTest {

    private final ExcelRecipientParser parser = new ExcelRecipientParser();

    @Test
    @DisplayName("Should parse valid rows and deduplicate identical emails")
    void testParseAndDeduplicate() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Recipients");

            // Header row
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("First Name");
            header.createCell(1).setCellValue("Last Name");
            header.createCell(2).setCellValue("Email Address");

            // Row 1: Valid
            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("Alice");
            r1.createCell(1).setCellValue("Smith");
            r1.createCell(2).setCellValue("alice@example.com");

            // Row 2: Duplicate of Alice
            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("Alice");
            r2.createCell(1).setCellValue("Duplicate");
            r2.createCell(2).setCellValue("alice@example.com");

            // Row 3: Invalid email
            Row r3 = sheet.createRow(3);
            r3.createCell(0).setCellValue("Bob");
            r3.createCell(1).setCellValue("Invalid");
            r3.createCell(2).setCellValue("not-an-email");

            // Row 4: Valid
            Row r4 = sheet.createRow(4);
            r4.createCell(0).setCellValue("Charlie");
            r4.createCell(1).setCellValue("Brown");
            r4.createCell(2).setCellValue("charlie@example.com");

            workbook.write(baos);
        }

        Campaign dummyCampaign = Campaign.builder().id(10L).name("Test Campaign").build();
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());

        ExcelRecipientParser.ParseResult result = parser.parseRecipients(bais, dummyCampaign);

        assertEquals(2, result.validRecipients().size());
        assertEquals(1, result.duplicatesSkipped());
        assertEquals(1, result.invalidEmailsSkipped());

        Recipient first = result.validRecipients().get(0);
        assertEquals("alice@example.com", first.getEmail());
        assertEquals("Alice", first.getFirstName());
    }
}
