package com.librarium.controller.web;

import com.librarium.model.Book;
import com.librarium.model.Borrowing;
import com.librarium.model.LibrarySettings;
import com.librarium.model.Member;
import com.librarium.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ReportWebController {

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowingService borrowingService;
    private final SettingsService settingsService;
    private final ReportExportService exportService;

    public ReportWebController(
            BookService bookService,
            MemberService memberService,
            BorrowingService borrowingService,
            SettingsService settingsService,
            ReportExportService exportService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowingService = borrowingService;
        this.settingsService = settingsService;
        this.exportService = exportService;
    }

    @GetMapping("/reports")
    public String reportsPage(@RequestParam(defaultValue = "books") String tab, Model model) {
        List<Book> books = bookService.getAllBooks();
        List<Member> members = memberService.getAllMembers();
        List<Borrowing> borrowings = borrowingService.getBorrowings(null, "ALL");

        model.addAttribute("activeTab", tab);
        model.addAttribute("books", books);
        model.addAttribute("members", members);
        model.addAttribute("borrowings", borrowings);
        return "reports/index";
    }

    @GetMapping("/reports/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam(defaultValue = "books") String type) {
        LibrarySettings settings = settingsService.getSettings();
        byte[] bytes;
        String filename;
        switch (type.toLowerCase()) {
            case "members" -> {
                bytes = exportService.exportMembersPdf(memberService.getAllMembers(), settings);
                filename = "librarium-members-report.pdf";
            }
            case "borrowings" -> {
                bytes = exportService.exportBorrowingsPdf(borrowingService.getBorrowings(null, "ALL"), settings);
                filename = "librarium-borrowings-report.pdf";
            }
            default -> {
                bytes = exportService.exportBooksPdf(bookService.getAllBooks(), settings);
                filename = "librarium-books-report.pdf";
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/reports/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(defaultValue = "books") String type) {
        LibrarySettings settings = settingsService.getSettings();
        byte[] bytes;
        String filename;
        switch (type.toLowerCase()) {
            case "members" -> {
                bytes = exportService.exportMembersExcel(memberService.getAllMembers());
                filename = "librarium-members-report.xlsx";
            }
            case "borrowings" -> {
                bytes = exportService.exportBorrowingsExcel(borrowingService.getBorrowings(null, "ALL"), settings);
                filename = "librarium-borrowings-report.xlsx";
            }
            default -> {
                bytes = exportService.exportBooksExcel(bookService.getAllBooks());
                filename = "librarium-books-report.xlsx";
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }
}
