package com.librarium.service;

import com.librarium.model.*;
import com.librarium.repository.BookRepository;
import com.librarium.repository.BorrowingRepository;
import com.librarium.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    public record MostBorrowedBookDto(Long bookId, String title, String author, String category, long borrowCount) {}

    public record DashboardStats(
            long totalBookTitles,
            long totalCopies,
            long availableCopies,
            long totalMembers,
            long activeBorrowings,
            long overdueBorrowings,
            FineService.FineSummary fineSummary,
            List<Book> recentBooks,
            List<Member> recentMembers,
            List<Borrowing> recentBorrowings,
            List<Borrowing> overdueList,
            List<MostBorrowedBookDto> mostBorrowedBooks,
            List<ActivityLog> recentActivities,
            List<String> monthlyLabels,
            List<Long> monthlyIssueCounts,
            List<String> categoryLabels,
            List<Long> categoryCounts
    ) {}

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final BorrowingRepository borrowingRepository;
    private final FineService fineService;
    private final ActivityService activityService;

    public DashboardService(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BorrowingRepository borrowingRepository,
            FineService fineService,
            ActivityService activityService) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.borrowingRepository = borrowingRepository;
        this.fineService = fineService;
        this.activityService = activityService;
    }

    @Transactional
    public DashboardStats getDashboardStats() {
        FineService.FineSummary fineSummary = fineService.getSummary();

        long totalTitles = bookRepository.count();
        long totalCopies = bookRepository.sumTotalCopies();
        long availableCopies = bookRepository.sumAvailableCopies();
        long totalMembers = memberRepository.count();
        long activeBorrowings = borrowingRepository.countByStatusNot(BorrowingStatus.RETURNED);
        long overdueCount = borrowingRepository.countOverdue(LocalDate.now());

        List<Book> recentBooks = bookRepository.findTop5ByOrderByIdDesc();
        List<Member> recentMembers = memberRepository.findTop5ByOrderByIdDesc();
        List<Borrowing> recentBorrowings = borrowingRepository.findTop5ByOrderByIdDesc();
        List<Borrowing> overdueList = borrowingRepository.findOverdueBorrowings(LocalDate.now());
        List<ActivityLog> recentActivities = activityService.getRecentActivities();

        List<MostBorrowedBookDto> mostBorrowed = borrowingRepository.findMostBorrowedBooks()
                .stream()
                .limit(5)
                .map(row -> new MostBorrowedBookDto(
                        (Long) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3],
                        ((Number) row[4]).longValue()
                ))
                .toList();

        // Monthly borrowing trend (last 6 months)
        List<Borrowing> allBorrowings = borrowingRepository.findAll();
        YearMonth currentMonth = YearMonth.now();
        List<String> monthlyLabels = new ArrayList<>();
        List<Long> monthlyCounts = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentMonth.minusMonths(i);
            monthlyLabels.add(ym.format(fmt));
            long count = allBorrowings.stream()
                    .filter(b -> b.getIssueDate() != null && YearMonth.from(b.getIssueDate()).equals(ym))
                    .count();
            monthlyCounts.add(count);
        }

        // Category breakdown
        List<String> categoryLabels = new ArrayList<>();
        List<Long> categoryCounts = new ArrayList<>();
        for (Object[] row : bookRepository.countBooksByCategory()) {
            categoryLabels.add((String) row[0]);
            categoryCounts.add(((Number) row[1]).longValue());
        }

        return new DashboardStats(
                totalTitles,
                totalCopies,
                availableCopies,
                totalMembers,
                activeBorrowings,
                overdueCount,
                fineSummary,
                recentBooks,
                recentMembers,
                recentBorrowings,
                overdueList,
                mostBorrowed,
                recentActivities,
                monthlyLabels,
                monthlyCounts,
                categoryLabels,
                categoryCounts
        );
    }
}
