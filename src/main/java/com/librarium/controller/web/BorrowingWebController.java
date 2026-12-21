package com.librarium.controller.web;

import com.librarium.service.BookService;
import com.librarium.service.BorrowingService;
import com.librarium.service.MemberService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class BorrowingWebController {

    private final BorrowingService borrowingService;
    private final BookService bookService;
    private final MemberService memberService;

    public BorrowingWebController(
            BorrowingService borrowingService,
            BookService bookService,
            MemberService memberService) {
        this.borrowingService = borrowingService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    @GetMapping("/borrowings")
    public String listBorrowings(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {
        model.addAttribute("borrowings", borrowingService.getBorrowings(q, status));
        model.addAttribute("availableBooks", bookService.getAllBooks().stream().filter(b -> b.getAvailable() > 0).toList());
        model.addAttribute("activeMembers", memberService.getAllMembers().stream().filter(m -> m.isActive()).toList());
        model.addAttribute("query", q != null ? q : "");
        model.addAttribute("selectedStatus", status);
        if ("true".equalsIgnoreCase(hxRequest)) {
            return "borrowings/index :: borrowingTableFragment";
        }
        return "borrowings/index";
    }

    @PostMapping("/borrowings/issue")
    public String issueBook(
            @RequestParam Long memberId,
            @RequestParam Long bookId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            RedirectAttributes redirectAttributes) {
        try {
            borrowingService.issueBook(memberId, bookId, dueDate);
            redirectAttributes.addFlashAttribute("successMessage", "Book issued successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/borrowings";
    }

    @PostMapping("/borrowings/{id}/return")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            borrowingService.returnBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/borrowings";
    }
}
