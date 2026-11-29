package com.mcm.util;

import com.mcm.entity.Campaign;
import com.mcm.entity.Recipient;
import com.mcm.enums.RecipientStatus;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Utility to parse recipient files (.xlsx and .xls) using Apache POI.
 * Validates email addresses and deduplicates entries within the sheet.
 */
@Component
public class ExcelRecipientParser {

    private static final Logger log = LoggerFactory.getLogger(ExcelRecipientParser.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public record ParseResult(
            List<Recipient> validRecipients,
            int totalRowsProcessed,
            int duplicatesSkipped,
            int invalidEmailsSkipped
    ) {}

    public ParseResult parseRecipients(InputStream inputStream, Campaign campaign) {
        List<Recipient> recipients = new ArrayList<>();
        Set<String> seenEmails = new HashSet<>();
        int totalRows = 0;
        int duplicates = 0;
        int invalid = 0;

        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                return new ParseResult(recipients, 0, 0, 0);
            }

            int emailColIndex = -1;
            int firstNameColIndex = -1;
            int lastNameColIndex = -1;

            for (Row row : sheet) {
                totalRows++;
                if (row.getRowNum() == 0) {
                    // Header detection
                    for (Cell cell : row) {
                        String header = getCellValueAsString(cell).trim().toLowerCase();
                        if (header.contains("email") || header.contains("mail")) {
                            emailColIndex = cell.getColumnIndex();
                        } else if (header.contains("first") || header.equals("name")) {
                            firstNameColIndex = cell.getColumnIndex();
                        } else if (header.contains("last") || header.contains("surname")) {
                            lastNameColIndex = cell.getColumnIndex();
                        }
                    }
                    if (emailColIndex == -1) {
                        emailColIndex = 0; // fallback to first column
                    }
                    continue;
                }

                Cell emailCell = row.getCell(emailColIndex);
                String email = emailCell != null ? getCellValueAsString(emailCell).trim().toLowerCase() : "";

                if (email.isEmpty()) {
                    continue;
                }

                if (!EMAIL_PATTERN.matcher(email).matches()) {
                    invalid++;
                    continue;
                }

                if (seenEmails.contains(email)) {
                    duplicates++;
                    continue;
                }

                seenEmails.add(email);

                String firstName = "";
                if (firstNameColIndex >= 0) {
                    Cell c = row.getCell(firstNameColIndex);
                    firstName = c != null ? getCellValueAsString(c).trim() : "";
                }

                String lastName = "";
                if (lastNameColIndex >= 0) {
                    Cell c = row.getCell(lastNameColIndex);
                    lastName = c != null ? getCellValueAsString(c).trim() : "";
                }

                Recipient r = new Recipient(campaign, email, firstName, lastName);
                r.setStatus(RecipientStatus.PENDING);
                recipients.add(r);
            }

            log.info("Parsed Excel for campaign {}: totalRows={}, valid={}, duplicates={}, invalid={}",
                    campaign.getId(), totalRows, recipients.size(), duplicates, invalid);

        } catch (Exception e) {
            log.error("Failed to parse recipient excel file: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Invalid Excel file format or corrupted document: " + e.getMessage(), e);
        }

        return new ParseResult(recipients, totalRows, duplicates, invalid);
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                }
                yield String.valueOf((long) cell.getNumericCellValue());
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}
