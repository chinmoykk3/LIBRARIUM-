package com.librarium.service;

import com.librarium.model.*;
import com.librarium.repository.BookRepository;
import com.librarium.repository.BorrowingRepository;
import com.librarium.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final SettingsService settingsService;
    private final ActivityService activityService;
    private final NotificationService notificationService;

    public BorrowingService(
            BorrowingRepository borrowingRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository,
            SettingsService settingsService,
            ActivityService activityService,
            NotificationService notificationService) {
        this.borrowingRepository = borrowingRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.settingsService = settingsService;
        this.activityService = activityService;
        this.notificationService = notificationService;
    }

    public List<Borrowing> getBorrowings(String query, String statusFilter) {
        List<Borrowing> list = (query != null && !query.isBlank())
                ? borrowingRepository.searchBorrowings(query.trim())
                : borrowingRepository.findAllByOrderByIdDesc();

        if (statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter)) {
            return list;
        }
        return list.stream()
                .filter(b -> b.getEffectiveStatus().name().equalsIgnoreCase(statusFilter))
                .toList();
    }

    @Transactional
    public Borrowing issueBook(Long memberId, Long bookId, LocalDate customDueDate) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));
        if (book.getAvailable() == null || book.getAvailable() <= 0) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" currently has no available copies.");
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));
        if (!member.isActive()) {
            throw new IllegalStateException("Member " + member.getFullName() + " is currently inactive.");
        }

        LibrarySettings settings = settingsService.getSettings();
        long activeCount = borrowingRepository.countByMemberIdAndStatusNot(memberId, BorrowingStatus.RETURNED);
        if (activeCount >= settings.getMaxBooksPerMember()) {
            throw new IllegalStateException(
                    member.getFullName() + " has reached the maximum borrowing limit (" + settings.getMaxBooksPerMember() + " books).");
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = (customDueDate != null && !customDueDate.isBefore(issueDate))
                ? customDueDate
                : issueDate.plusDays(settings.getBorrowDays());

        Borrowing borrowing = new Borrowing();
        borrowing.setBook(book);
        borrowing.setMember(member);
        borrowing.setIssueDate(issueDate);
        borrowing.setDueDate(dueDate);
        borrowing.setStatus(BorrowingStatus.ISSUED);
        borrowing.setFineAmount(BigDecimal.ZERO);
        borrowing.setFinePaid(false);

        book.setAvailable(book.getAvailable() - 1);
        bookRepository.save(book);

        Borrowing saved = borrowingRepository.save(borrowing);
        String msg = "\"" + book.getTitle() + "\" issued to " + member.getFullName() + " (due " + dueDate + ").";
        activityService.log("Book Issued", msg, ActivityType.BORROW);
        notificationService.notify("Book Issued", msg, ActivityType.BORROW);
        return saved;
    }

    @Transactional
    public Borrowing returnBook(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing record not found."));

        if (borrowing.getStatus() == BorrowingStatus.RETURNED) {
            throw new IllegalStateException("This book has already been returned.");
        }

        LibrarySettings settings = settingsService.getSettings();
        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus(BorrowingStatus.RETURNED);

        long lateDays = borrowing.getLateDays();
        BigDecimal fine = settings.getFinePerDay().multiply(BigDecimal.valueOf(lateDays));
        borrowing.setFineAmount(fine);
        if (fine.compareTo(BigDecimal.ZERO) == 0) {
            borrowing.setFinePaid(true);
        }

        Book book = borrowing.getBook();
        int nextAvailable = Math.min(book.getQuantity(), (book.getAvailable() != null ? book.getAvailable() : 0) + 1);
        book.setAvailable(nextAvailable);
        bookRepository.save(book);

        Borrowing saved = borrowingRepository.save(borrowing);
        String msg = "\"" + book.getTitle() + "\" returned by " + borrowing.getMember().getFullName()
                + (lateDays > 0 ? " (" + lateDays + " day(s) late, fine " + settings.getCurrencySymbol() + fine + ")." : ".");
        activityService.log("Book Returned", msg, ActivityType.BORROW);
        if (lateDays > 0) {
            notificationService.notify("Late Return Recorded", msg, ActivityType.FINE);
        }
        return saved;
    }
}
