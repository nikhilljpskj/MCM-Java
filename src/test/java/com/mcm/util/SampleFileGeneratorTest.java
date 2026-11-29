package com.mcm.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Sample File Generator")
class SampleFileGeneratorTest {

    @Test
    @DisplayName("Generate sample XLSX and DOCX files for testing")
    void generateSampleFiles() throws IOException {
        File samplesDir = new File("samples");
        if (!samplesDir.exists()) {
            samplesDir.mkdirs();
        }

        // 1. Generate Excel Recipient File (.xlsx)
        File excelFile = new File(samplesDir, "recipients_sample.xlsx");
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Recipients");

            // Style for Header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Create Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"First Name", "Last Name", "Email Address", "Phone Number", "Company", "City"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Sample Data (12 realistic rows including testing accounts)
            String[][] data = {
                {"Nikhil", "Developer", "mail.mails4mail@gmail.com", "+91-9876543210", "TechCorp Global", "Bangalore"},
                {"John", "Doe", "john.doe@example.com", "+1-555-0101", "Acme Industries", "New York"},
                {"Jane", "Smith", "jane.smith@example.org", "+1-555-0102", "Stark Enterprises", "San Francisco"},
                {"Rahul", "Sharma", "rahul.sharma@example.in", "+91-9812345678", "Infosys Ltd", "Hyderabad"},
                {"Emily", "Davis", "emily.davis@example.com", "+44-20-7946-0912", "Apex Solutions", "London"},
                {"Michael", "Brown", "michael.brown@example.co.uk", "+44-20-7946-0913", "Barclays Tech", "Manchester"},
                {"Priya", "Patel", "priya.patel@example.com", "+91-9988776655", "Tata Consultancy", "Mumbai"},
                {"David", "Wilson", "david.wilson@example.net", "+1-555-0104", "Oracle Cloud Corp", "Austin"},
                {"Sarah", "Connor", "sarah.connor@cyberdyne.org", "+1-555-0105", "Cyberdyne Systems", "Los Angeles"},
                {"Amit", "Verma", "amit.verma@example.com", "+91-9123456780", "Wipro Digital", "Pune"},
                {"Alice", "Wonderland", "alice.w@example.com", "+1-555-0106", "Looking Glass Inc", "Chicago"},
                {"Robert", "Taylor", "robert.taylor@example.org", "+1-555-0107", "Global Logistics", "Toronto"}
            };

            for (int r = 0; r < data.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < data[r].length; c++) {
                    row.createCell(c).setCellValue(data[r][c]);
                }
            }

            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(excelFile)) {
                workbook.write(fos);
            }
        }
        assertTrue(excelFile.exists() && excelFile.length() > 0);

        // 2. Generate DOCX Email Template (.docx)
        File docxFile = new File(samplesDir, "campaign_template_sample.docx");
        try (XWPFDocument doc = new XWPFDocument()) {
            // Document Title (Heading 1)
            XWPFParagraph h1 = doc.createParagraph();
            h1.setStyle("Heading 1");
            XWPFRun r1 = h1.createRun();
            r1.setText("Welcome to the MCM Exclusive Enterprise Update, {{firstName}}!");
            r1.setBold(true);
            r1.setFontSize(18);
            r1.setColor("1E3A8A");

            // Greeting Paragraph
            XWPFParagraph p1 = doc.createParagraph();
            XWPFRun r2 = p1.createRun();
            r2.setText("Dear {{firstName}} {{lastName}},");
            r2.setFontSize(12);

            // Intro body
            XWPFParagraph p2 = doc.createParagraph();
            XWPFRun r3 = p2.createRun();
            r3.setText("We are excited to share our latest high-performance infrastructure release for ");
            r3.setFontSize(11);
            XWPFRun rBold = p2.createRun();
            rBold.setText("Mail Campaign Manager (MCM)");
            rBold.setBold(true);
            XWPFRun r3b = p2.createRun();
            r3b.setText(". This platform is engineered with ");
            XWPFRun rTech = p2.createRun();
            rTech.setText("Java 17, Spring Boot 3, Oracle Database, and Redis 7");
            rTech.setItalic(true);
            rTech.setColor("2563EB");
            XWPFRun r3c = p2.createRun();
            r3c.setText(" to deliver resilient, asynchronous batch email distribution.");

            // Sub-heading (Heading 2)
            XWPFParagraph h2 = doc.createParagraph();
            h2.setStyle("Heading 2");
            XWPFRun rH2 = h2.createRun();
            rH2.setText("Your Account Overview & Benefits");
            rH2.setBold(true);
            rH2.setFontSize(14);
            rH2.setColor("2563EB");

            // Key Highlights List / Paragraph
            XWPFParagraph p3 = doc.createParagraph();
            XWPFRun r4 = p3.createRun();
            r4.setText("As a valued contact at {{email}}, here is what you unlock with this release:");

            // Table of Features
            XWPFTable table = doc.createTable(4, 2);
            table.setWidth("100%");

            table.getRow(0).getCell(0).setText("Feature / Capability");
            table.getRow(0).getCell(1).setText("Business Impact");

            table.getRow(1).getCell(0).setText("Redis 7 Job Queue");
            table.getRow(1).getCell(1).setText("Sub-millisecond queueing, zero lock contention");

            table.getRow(2).getCell(0).setText("Oracle Relational Tracking");
            table.getRow(2).getCell(1).setText("ACID transaction guarantees and audit compliance");

            table.getRow(3).getCell(0).setText("Automated Working Hours");
            table.getRow(3).getCell(1).setText("Permitted hour windows (08:00 - 20:00) with auto-resume");

            // Call to Action
            XWPFParagraph pCallToAction = doc.createParagraph();
            XWPFRun rCta = pCallToAction.createRun();
            rCta.setText("\nNeed to adjust your campaign preferences or delivery schedules? Simply reply to this email or visit your admin console.");
            rCta.setFontSize(11);

            // Sign-off
            XWPFParagraph pSignOff = doc.createParagraph();
            XWPFRun rSign = pSignOff.createRun();
            rSign.setText("Best regards,\nThe Mail Campaign Manager Enterprise Team\nmail.mails4mail@gmail.com");
            rSign.setItalic(true);
            rSign.setColor("64748B");

            try (FileOutputStream fos = new FileOutputStream(docxFile)) {
                doc.write(fos);
            }
        }
        assertTrue(docxFile.exists() && docxFile.length() > 0);
    }
}
