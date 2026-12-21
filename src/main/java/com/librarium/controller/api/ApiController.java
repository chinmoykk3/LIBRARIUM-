package com.librarium.controller.api;

import com.librarium.model.Book;
import com.librarium.model.Borrowing;
import com.librarium.model.LibrarySettings;
import com.librarium.model.Member;
import com.librarium.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowingService borrowingService;
    private final FineService fineService;
    private final DashboardService dashboardService;
    private final SettingsService settingsService;

    public ApiController(
            BookService bookService,
            MemberService memberService,
            BorrowingService borrowingService,
            FineService fineService,
            DashboardService dashboardService,
            SettingsService settingsService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowingService = borrowingService;
        this.fineService = fineService;
        this.dashboardService = dashboardService;
        this.settingsService = settingsService;
    }

    @GetMapping("/dashboard")
    public DashboardService.DashboardStats dashboard() {
        return dashboardService.getDashboardStats();
    }

    @GetMapping("/books")
    public List<Book> getBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category) {
        return bookService.searchBooks(q, category);
    }

    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PostMapping("/books")
    public Book createBook(@RequestBody Book book) {
        return bookService.createBook(book, null);
    }

    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book book) {
        return bookService.updateBook(id, book, null);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Map<String, String>> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok(Map.of("message", "Book deleted successfully"));
    }

    @GetMapping("/members")
    public List<Member> getMembers(@RequestParam(required = false) String q) {
        return memberService.searchMembers(q, null);
    }

    @PostMapping("/members")
    public Member createMember(@RequestBody Member member) {
        return memberService.createMember(member);
    }

    @PutMapping("/members/{id}")
    public Member updateMember(@PathVariable Long id, @RequestBody Member member) {
        return memberService.updateMember(id, member);
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<Map<String, String>> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.ok(Map.of("message", "Member deleted successfully"));
    }

    @GetMapping("/borrowings")
    public List<Borrowing> getBorrowings(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status) {
        return borrowingService.getBorrowings(q, status);
    }

    @PostMapping("/borrowings/issue")
    public Borrowing issueBook(@RequestBody Map<String, Long> payload) {
        return borrowingService.issueBook(payload.get("memberId"), payload.get("bookId"), null);
    }

    @PutMapping("/borrowings/return/{id}")
    public Borrowing returnBook(@PathVariable Long id) {
        return borrowingService.returnBook(id);
    }

    @GetMapping("/fines")
    public List<Borrowing> getFines() {
        return fineService.syncAndGetAllFines();
    }

    @PostMapping("/fines/{id}/pay")
    public Borrowing payFine(@PathVariable Long id) {
        return fineService.payFine(id);
    }

    @GetMapping("/settings")
    public LibrarySettings getSettings() {
        return settingsService.getSettings();
    }

    @PutMapping("/settings")
    public LibrarySettings updateSettings(@RequestBody LibrarySettings settings) {
        return settingsService.updateSettings(settings);
    }

    @GetMapping("/search")
    public Map<String, Object> globalSearch(@RequestParam(defaultValue = "") String q) {
        return Map.of(
                "books", bookService.searchBooks(q, null),
                "members", memberService.searchMembers(q, null)
        );
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessError(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
}
