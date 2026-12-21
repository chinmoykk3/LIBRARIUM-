package com.librarium.repository;

import com.librarium.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findAllByOrderByIdDesc();

    List<Book> findTop5ByOrderByIdDesc();

    boolean existsByIsbnIgnoreCase(String isbn);

    boolean existsByIsbnIgnoreCaseAndIdNot(String isbn, Long id);

    @Query("""
            SELECT b FROM Book b
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.category) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:category IS NULL OR :category = '' OR LOWER(b.category) = LOWER(:category))
            ORDER BY b.id DESC
            """)
    List<Book> searchBooks(@Param("query") String query, @Param("category") String category);

    @Query("SELECT DISTINCT b.category FROM Book b ORDER BY b.category ASC")
    List<String> findAllCategories();

    @Query("SELECT b.category, COUNT(b) FROM Book b GROUP BY b.category ORDER BY COUNT(b) DESC")
    List<Object[]> countBooksByCategory();

    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Book b")
    long sumTotalCopies();

    @Query("SELECT COALESCE(SUM(b.available), 0) FROM Book b")
    long sumAvailableCopies();
}
