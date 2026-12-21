package com.librarium.service;

import com.librarium.model.Book;
import com.librarium.model.Borrowing;
import com.librarium.model.LibrarySettings;
import com.librarium.model.Member;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportExportService {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] exportBooksPdf(List<Book> books, LibrarySettings settings) {
        List<String> headers = List.of("ID", "Title", "Author", "Category", "ISBN", "Copies", "Available", "Year");
        List<List<String>> rows = books.stream()
                .map(b -> List.of(
                        String.valueOf(b.getId()),
                        safe(b.getTitle()),
                        safe(b.getAuthor()),
                        safe(b.getCategory()),
                        safe(b.getIsbn()),
                        String.valueOf(b.getQuantity()),
                        String.valueOf(b.getAvailable()),
                        b.getPublishedYear() != null ? String.valueOf(b.getPublishedYear()) : "-"
                ))
                .toList();
        return buildPdfReport(settings.getLibraryName() + " — Books Catalog Report", headers, rows);
    }

    public byte[] exportMembersPdf(List<Member> members, LibrarySettings settings) {
        List<String> headers = List.of("ID", "Full Name", "Email", "Phone", "Membership", "Join Date", "Status");
        List<List<String>> rows = members.stream()
                .map(m -> List.of(
                        String.valueOf(m.getId()),
                        safe(m.getFullName()),
                        safe(m.getEmail()),
                        safe(m.getPhone()),
                        m.getMembershipType().name(),
                        m.getJoinDate() != null ? m.getJoinDate().toString() : "-",
                        m.isActive() ? "Active" : "Inactive"
                ))
                .toList();
        return buildPdfReport(settings.getLibraryName() + " — Members Directory Report", headers, rows);
    }

    public byte[] exportBorrowingsPdf(List<Borrowing> borrowings, LibrarySettings settings) {
        List<String> headers = List.of("ID", "Book", "Member", "Issue Date", "Due Date", "Return Date", "Status", "Fine");
        List<List<String>> rows = borrowings.stream()
                .map(b -> List.of(
                        String.valueOf(b.getId()),
                        safe(b.getBook().getTitle()),
                        safe(b.getMember().getFullName()),
                        b.getIssueDate() != null ? b.getIssueDate().toString() : "-",
                        b.getDueDate() != null ? b.getDueDate().toString() : "-",
                        b.getReturnDate() != null ? b.getReturnDate().toString() : "-",
                        b.getEffectiveStatus().name(),
                        settings.getCurrencySymbol() + b.getFineAmount() + (b.isFinePaid() ? " (Paid)" : "")
                ))
                .toList();
        return buildPdfReport(settings.getLibraryName() + " — Borrowings & Fines Report", headers, rows);
    }

    public byte[] exportBooksExcel(List<Book> books) {
        List<String> headers = List.of("ID", "Title", "Author", "Category", "ISBN", "Quantity", "Available", "Published Year", "Shelf");
        List<List<String>> rows = books.stream()
                .map(b -> List.of(
                        String.valueOf(b.getId()),
                        safe(b.getTitle()),
                        safe(b.getAuthor()),
                        safe(b.getCategory()),
                        safe(b.getIsbn()),
                        String.valueOf(b.getQuantity()),
                        String.valueOf(b.getAvailable()),
                        b.getPublishedYear() != null ? String.valueOf(b.getPublishedYear()) : "",
                        safe(b.getShelfLocation())
                ))
                .toList();
        return buildExcelReport("Books", headers, rows);
    }

    public byte[] exportMembersExcel(List<Member> members) {
        List<String> headers = List.of("ID", "Full Name", "Email", "Phone", "Address", "Membership", "Join Date", "Status");
        List<List<String>> rows = members.stream()
                .map(m -> List.of(
                        String.valueOf(m.getId()),
                        safe(m.getFullName()),
                        safe(m.getEmail()),
                        safe(m.getPhone()),
                        safe(m.getAddress()),
                        m.getMembershipType().name(),
                        m.getJoinDate() != null ? m.getJoinDate().toString() : "",
                        m.isActive() ? "Active" : "Inactive"
                ))
                .toList();
        return buildExcelReport("Members", headers, rows);
    }

    public byte[] exportBorrowingsExcel(List<Borrowing> borrowings, LibrarySettings settings) {
        List<String> headers = List.of("ID", "Book Title", "Member Name", "Issue Date", "Due Date", "Return Date", "Status", "Late Days", "Fine (" + settings.getCurrencySymbol() + ")", "Fine Paid");
        List<List<String>> rows = borrowings.stream()
                .map(b -> List.of(
                        String.valueOf(b.getId()),
                        safe(b.getBook().getTitle()),
                        safe(b.getMember().getFullName()),
                        b.getIssueDate() != null ? b.getIssueDate().toString() : "",
                        b.getDueDate() != null ? b.getDueDate().toString() : "",
                        b.getReturnDate() != null ? b.getReturnDate().toString() : "",
                        b.getEffectiveStatus().name(),
                        String.valueOf(b.getLateDays()),
                        b.getFineAmount().toPlainString(),
                        b.isFinePaid() ? "Yes" : "No"
                ))
                .toList();
        return buildExcelReport("Borrowings", headers, rows);
    }

    private byte[] buildPdfReport(String title, List<String> headers, List<List<String>> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(30, 41, 59));
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(100, 116, 139));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(15, 23, 42));

            Paragraph heading = new Paragraph(title, titleFont);
            heading.setSpacingAfter(4);
            doc.add(heading);

            Paragraph meta = new Paragraph("Generated on " + LocalDateTime.now().format(TS_FORMAT) + " • Total records: " + rows.size(), metaFont);
            meta.setSpacingAfter(14);
            doc.add(meta);

            PdfPTable table = new PdfPTable(headers.size());
            table.setWidthPercentage(100);

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(79, 70, 229));
                cell.setPadding(7);
                cell.setBorderColor(new Color(226, 232, 240));
                table.addCell(cell);
            }

            boolean alt = false;
            for (List<String> row : rows) {
                Color bg = alt ? new Color(248, 250, 252) : Color.WHITE;
                for (String value : row) {
                    PdfPCell cell = new PdfPCell(new Phrase(value, cellFont));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(6);
                    cell.setBorderColor(new Color(226, 232, 240));
                    table.addCell(cell);
                }
                alt = !alt;
            }

            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to export PDF report", ex);
        }
    }

    private byte[] buildExcelReport(String sheetName, List<String> headers, List<List<String>> rows) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                List<String> values = rows.get(r);
                for (int c = 0; c < values.size(); c++) {
                    row.createCell(c).setCellValue(values.get(c));
                }
            }

            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to export Excel report", ex);
        }
    }

    private String safe(String val) {
        return val == null || val.isBlank() ? "-" : val;
    }
}
