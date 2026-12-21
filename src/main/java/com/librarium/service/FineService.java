package com.librarium.service;

import com.librarium.model.ActivityType;
import com.librarium.model.Borrowing;
import com.librarium.model.BorrowingStatus;
import com.librarium.model.LibrarySettings;
import com.librarium.repository.BorrowingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    public record FineSummary(
            BigDecimal totalFines,
            BigDecimal collectedFines,
            BigDecimal pendingFines,
            long unpaidCount,
            long overdueCount
    ) {}

    private final BorrowingRepository borrowingRepository;
    private final SettingsService settingsService;
    private final ActivityService activityService;
    private final NotificationService notificationService;

    public FineService(
            BorrowingRepository borrowingRepository,
            SettingsService settingsService,
            ActivityService activityService,
            NotificationService notificationService) {
        this.borrowingRepository = borrowingRepository;
        this.settingsService = settingsService;
        this.activityService = activityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public List<Borrowing> syncAndGetAllFines() {
        LibrarySettings settings = settingsService.getSettings();
        List<Borrowing> all = borrowingRepository.findAllByOrderByIdDesc();
        boolean dirty = false;

        for (Borrowing b : all) {
            long lateDays = b.getLateDays();
            BigDecimal computedFine = settings.getFinePerDay().multiply(BigDecimal.valueOf(lateDays));
            if (b.getFineAmount() == null || b.getFineAmount().compareTo(computedFine) != 0) {
                b.setFineAmount(computedFine);
                dirty = true;
            }
            if (b.getStatus() == BorrowingStatus.ISSUED && b.isCurrentlyOverdue()) {
                b.setStatus(BorrowingStatus.OVERDUE);
                dirty = true;
            }
        }
        if (dirty) {
            borrowingRepository.saveAll(all);
        }

        return all.stream()
                .filter(b -> b.getFineAmount().compareTo(BigDecimal.ZERO) > 0 || b.isCurrentlyOverdue())
                .toList();
    }

    @Transactional
    public FineSummary getSummary() {
        List<Borrowing> fineRecords = syncAndGetAllFines();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal collected = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        long unpaidCount = 0;
        long overdueCount = 0;

        for (Borrowing b : fineRecords) {
            BigDecimal amount = b.getFineAmount() != null ? b.getFineAmount() : BigDecimal.ZERO;
            total = total.add(amount);
            if (b.isFinePaid()) {
                collected = collected.add(amount);
            } else if (amount.compareTo(BigDecimal.ZERO) > 0) {
                pending = pending.add(amount);
                unpaidCount++;
            }
            if (b.isCurrentlyOverdue()) {
                overdueCount++;
            }
        }
        return new FineSummary(total, collected, pending, unpaidCount, overdueCount);
    }

    @Transactional
    public Borrowing payFine(Long borrowingId) {
        syncAndGetAllFines();
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing record not found."));

        if (borrowing.getFineAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("No fine is due for this borrowing record.");
        }
        if (borrowing.isFinePaid()) {
            throw new IllegalStateException("Fine is already marked as paid.");
        }

        borrowing.setFinePaid(true);
        borrowing.setPaidAt(LocalDateTime.now());
        Borrowing saved = borrowingRepository.save(borrowing);

        LibrarySettings settings = settingsService.getSettings();
        String msg = settings.getCurrencySymbol() + saved.getFineAmount()
                + " fine paid by " + saved.getMember().getFullName()
                + " for \"" + saved.getBook().getTitle() + "\".";
        activityService.log("Fine Paid", msg, ActivityType.FINE);
        notificationService.notify("Fine Collected", msg, ActivityType.FINE);
        return saved;
    }
}
