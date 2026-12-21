package com.librarium.repository;

import com.librarium.model.Borrowing;
import com.librarium.model.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findAllByOrderByIdDesc();

    List<Borrowing> findTop5ByOrderByIdDesc();

    long countByBookId(Long bookId);

    long countByMemberId(Long memberId);

    long countByMemberIdAndStatusNot(Long memberId, BorrowingStatus status);

    long countByStatusNot(BorrowingStatus status);

    @Query("SELECT COUNT(b) FROM Borrowing b WHERE b.status <> com.librarium.model.BorrowingStatus.RETURNED AND b.dueDate < :today")
    long countOverdue(@Param("today") LocalDate today);

    @Query("SELECT b FROM Borrowing b WHERE b.status <> com.librarium.model.BorrowingStatus.RETURNED AND b.dueDate < :today ORDER BY b.dueDate ASC")
    List<Borrowing> findOverdueBorrowings(@Param("today") LocalDate today);

    @Query("""
            SELECT b FROM Borrowing b
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(b.book.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.member.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.book.isbn) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY b.id DESC
            """)
    List<Borrowing> searchBorrowings(@Param("query") String query);

    @Query("SELECT b.book.id, b.book.title, b.book.author, b.book.category, COUNT(b) AS cnt FROM Borrowing b GROUP BY b.book.id, b.book.title, b.book.author, b.book.category ORDER BY cnt DESC")
    List<Object[]> findMostBorrowedBooks();
}
