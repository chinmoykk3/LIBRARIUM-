package com.librarium.service;

import com.librarium.model.ActivityType;
import com.librarium.model.Book;
import com.librarium.repository.BookRepository;
import com.librarium.repository.BorrowingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class BookService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");

    private final BookRepository bookRepository;
    private final BorrowingRepository borrowingRepository;
    private final ActivityService activityService;
    private final Path uploadDir;

    public BookService(
            BookRepository bookRepository,
            BorrowingRepository borrowingRepository,
            ActivityService activityService,
            @Value("${librarium.upload.dir:./uploads/covers}") String uploadDir) {
        this.bookRepository = bookRepository;
        this.borrowingRepository = borrowingRepository;
        this.activityService = activityService;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAllByOrderByIdDesc();
    }

    public List<Book> searchBooks(String query, String category) {
        return bookRepository.searchBooks(
                query != null ? query.trim() : null,
                category != null ? category.trim() : null
        );
    }

    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + id));
    }

    @Transactional
    public Book createBook(Book form, MultipartFile coverFile) {
        if (bookRepository.existsByIsbnIgnoreCase(form.getIsbn().trim())) {
            throw new IllegalArgumentException("A book with ISBN '" + form.getIsbn() + "' already exists.");
        }
        Book book = new Book();
        applyBookFields(book, form);
        book.setAvailable(book.getQuantity());
        if (coverFile != null && !coverFile.isEmpty()) {
            book.setCoverImage(storeCoverFile(coverFile));
        }
        Book saved = bookRepository.save(book);
        activityService.log("Book Added", "\"" + saved.getTitle() + "\" was added to the catalog.", ActivityType.BOOK);
        return saved;
    }

    @Transactional
    public Book updateBook(Long id, Book form, MultipartFile coverFile) {
        Book existing = getBookById(id);
        if (bookRepository.existsByIsbnIgnoreCaseAndIdNot(form.getIsbn().trim(), id)) {
            throw new IllegalArgumentException("Another book already uses ISBN '" + form.getIsbn() + "'.");
        }
        int previousQuantity = existing.getQuantity() != null ? existing.getQuantity() : 0;
        int previousAvailable = existing.getAvailable() != null ? existing.getAvailable() : 0;
        int checkedOutCopies = Math.max(0, previousQuantity - previousAvailable);

        applyBookFields(existing, form);
        if (existing.getQuantity() < checkedOutCopies) {
            throw new IllegalArgumentException(
                    "Quantity cannot be less than currently borrowed copies (" + checkedOutCopies + ").");
        }
        if (form.getAvailable() != null) {
            int bounded = Math.max(0, Math.min(form.getAvailable(), existing.getQuantity()));
            existing.setAvailable(bounded);
        } else {
            existing.setAvailable(existing.getQuantity() - checkedOutCopies);
        }

        if (coverFile != null && !coverFile.isEmpty()) {
            existing.setCoverImage(storeCoverFile(coverFile));
        }

        Book saved = bookRepository.save(existing);
        activityService.log("Book Updated", "\"" + saved.getTitle() + "\" details were updated.", ActivityType.BOOK);
        return saved;
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = getBookById(id);
        if (borrowingRepository.countByBookId(id) > 0) {
            throw new IllegalStateException("Cannot delete \"" + book.getTitle() + "\" because it has borrowing history.");
        }
        bookRepository.delete(book);
        activityService.log("Book Deleted", "\"" + book.getTitle() + "\" was removed from the catalog.", ActivityType.BOOK);
    }

    private void applyBookFields(Book target, Book source) {
        target.setTitle(source.getTitle().trim());
        target.setAuthor(source.getAuthor().trim());
        target.setCategory(source.getCategory().trim());
        target.setIsbn(source.getIsbn().trim());
        target.setQuantity(source.getQuantity() != null ? source.getQuantity() : 1);
        target.setPublishedYear(source.getPublishedYear());
        target.setShelfLocation(source.getShelfLocation() != null ? source.getShelfLocation().trim() : null);
        target.setDescription(source.getDescription() != null ? source.getDescription().trim() : null);
    }

    private String storeCoverFile(MultipartFile file) {
        String original = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "cover.png");
        String ext = StringUtils.getFilenameExtension(original);
        String safeExt = (ext != null && ALLOWED_EXTENSIONS.contains(ext.toLowerCase())) ? ext.toLowerCase() : "png";
        String filename = UUID.randomUUID() + "." + safeExt;
        try {
            Files.createDirectories(uploadDir);
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir)) {
                throw new IllegalArgumentException("Invalid upload path.");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return filename;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save book cover image", ex);
        }
    }
}
