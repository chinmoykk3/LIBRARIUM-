package com.librarium.config;

import com.librarium.model.*;
import com.librarium.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final BorrowingRepository borrowingRepository;
    private final LibrarySettingsRepository settingsRepository;
    private final ActivityLogRepository activityLogRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            AppUserRepository userRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BorrowingRepository borrowingRepository,
            LibrarySettingsRepository settingsRepository,
            ActivityLogRepository activityLogRepository,
            NotificationRepository notificationRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.borrowingRepository = borrowingRepository;
        this.settingsRepository = settingsRepository;
        this.activityLogRepository = activityLogRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (settingsRepository.count() == 0) {
            LibrarySettings settings = new LibrarySettings();
            settings.setId(1L);
            settings.setLibraryName("Librarium");
            settings.setLibraryEmail("library@librarium.edu");
            settings.setLibraryPhone("+91 98765 43210");
            settings.setLibraryAddress("Central Knowledge Wing, Academic Campus");
            settings.setBorrowDays(7);
            settings.setFinePerDay(BigDecimal.valueOf(5));
            settings.setMaxBooksPerMember(3);
            settings.setCurrencySymbol("₹");
            settingsRepository.save(settings);
        }

        if (userRepository.count() == 0) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setFullName("Librarium Admin");
            admin.setEmail("admin@librarium.local");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            AppUser student = new AppUser();
            student.setUsername("student");
            student.setFullName("Aarav Sharma");
            student.setEmail("student@librarium.local");
            student.setPassword(passwordEncoder.encode("student123"));
            student.setRole(Role.STUDENT);

            userRepository.saveAll(List.of(admin, student));
        }

        if (bookRepository.count() == 0 && memberRepository.count() == 0) {
            List<Book> books = bookRepository.saveAll(List.of(
                    makeBook("Effective Java", "Joshua Bloch", "Software Engineering", "978-0134685991", 5, 4, 2018, "A-101", "Comprehensive guide to best practices for the Java platform."),
                    makeBook("Clean Code", "Robert C. Martin", "Software Engineering", "978-0132350884", 4, 3, 2008, "A-102", "A handbook of agile software craftsmanship."),
                    makeBook("Designing Data-Intensive Applications", "Martin Kleppmann", "Distributed Systems", "978-1449373320", 3, 2, 2017, "B-204", "The big ideas behind reliable, scalable, and maintainable systems."),
                    makeBook("Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", "978-0262046305", 6, 6, 2022, "B-101", "Comprehensive textbook covering a broad range of algorithms in depth."),
                    makeBook("Spring in Action", "Craig Walls", "Java Frameworks", "978-1617297571", 4, 4, 2022, "A-108", "Hands-on guide to building enterprise Java applications with Spring Boot."),
                    makeBook("The Pragmatic Programmer", "David Thomas", "Software Engineering", "978-0135957059", 3, 3, 2019, "A-105", "Your journey to mastery, 20th anniversary edition."),
                    makeBook("Atomic Habits", "James Clear", "Self-Development", "978-0735211292", 5, 4, 2018, "C-301", "Tiny changes, remarkable results."),
                    makeBook("Dune", "Frank Herbert", "Science Fiction", "978-0441172719", 4, 4, 1965, "D-112", "Classic science fiction epic set on the desert planet Arrakis.")
            ));

            List<Member> members = memberRepository.saveAll(List.of(
                    makeMember("Aarav Sharma", "aarav.sharma@campus.edu", "+91 98111 22334", "Hostel Block B, Room 204", MembershipType.STUDENT, LocalDate.now().minusMonths(6)),
                    makeMember("Priya Das", "priya.das@campus.edu", "+91 98222 33445", "Faculty Quarters 12", MembershipType.FACULTY, LocalDate.now().minusMonths(10)),
                    makeMember("Rohan Kalita", "rohan.kalita@campus.edu", "+91 98333 44556", "Guwahati Tech Park", MembershipType.PREMIUM, LocalDate.now().minusMonths(3)),
                    makeMember("Meera Nair", "meera.nair@campus.edu", "+91 98444 55667", "North Campus Wing 4", MembershipType.STUDENT, LocalDate.now().minusMonths(2)),
                    makeMember("Kabir Sen", "kabir.sen@campus.edu", "+91 98555 66778", "City Library Annexe", MembershipType.STANDARD, LocalDate.now().minusWeeks(3))
            ));

            // Seed realistic borrowings (active, returned, and one overdue for immediate fine/dashboard showcase)
            Borrowing b1 = new Borrowing();
            b1.setBook(books.get(0));
            b1.setMember(members.get(0));
            b1.setIssueDate(LocalDate.now().minusDays(11));
            b1.setDueDate(LocalDate.now().minusDays(4));
            b1.setStatus(BorrowingStatus.OVERDUE);
            b1.setFineAmount(BigDecimal.valueOf(20));
            b1.setFinePaid(false);

            Borrowing b2 = new Borrowing();
            b2.setBook(books.get(1));
            b2.setMember(members.get(1));
            b2.setIssueDate(LocalDate.now().minusDays(2));
            b2.setDueDate(LocalDate.now().plusDays(5));
            b2.setStatus(BorrowingStatus.ISSUED);

            Borrowing b3 = new Borrowing();
            b3.setBook(books.get(2));
            b3.setMember(members.get(2));
            b3.setIssueDate(LocalDate.now().minusDays(1));
            b3.setDueDate(LocalDate.now().plusDays(6));
            b3.setStatus(BorrowingStatus.ISSUED);

            Borrowing b4 = new Borrowing();
            b4.setBook(books.get(6));
            b4.setMember(members.get(3));
            b4.setIssueDate(LocalDate.now().minusDays(18));
            b4.setDueDate(LocalDate.now().minusDays(11));
            b4.setReturnDate(LocalDate.now().minusDays(9));
            b4.setStatus(BorrowingStatus.RETURNED);
            b4.setFineAmount(BigDecimal.valueOf(10));
            b4.setFinePaid(true);

            Borrowing b5 = new Borrowing();
            b5.setBook(books.get(4));
            b5.setMember(members.get(4));
            b5.setIssueDate(LocalDate.now().minusMonths(1).minusDays(4));
            b5.setDueDate(LocalDate.now().minusMonths(1).plusDays(3));
            b5.setReturnDate(LocalDate.now().minusMonths(1).plusDays(1));
            b5.setStatus(BorrowingStatus.RETURNED);

            borrowingRepository.saveAll(List.of(b1, b2, b3, b4, b5));

            activityLogRepository.saveAll(List.of(
                    new ActivityLog("System Initialized", "Librarium Java edition initialized with sample catalog and members.", ActivityType.SETTINGS),
                    new ActivityLog("Book Issued", "\"Effective Java\" issued to Aarav Sharma.", ActivityType.BORROW),
                    new ActivityLog("Fine Paid", "₹10 fine paid by Meera Nair for \"Atomic Habits\".", ActivityType.FINE),
                    new ActivityLog("Book Issued", "\"Clean Code\" issued to Priya Das.", ActivityType.BORROW)
            ));

            notificationRepository.saveAll(List.of(
                    new Notification("Overdue Alert", "\"Effective Java\" borrowed by Aarav Sharma is 4 days overdue.", ActivityType.FINE),
                    new Notification("Welcome to Librarium Java", "Spring Boot 3 + Thymeleaf + HTMX stack is live.", ActivityType.SETTINGS)
            ));
        }
    }

    private Book makeBook(String title, String author, String category, String isbn, int qty, int avail, int year, String shelf, String desc) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setIsbn(isbn);
        b.setQuantity(qty);
        b.setAvailable(avail);
        b.setPublishedYear(year);
        b.setShelfLocation(shelf);
        b.setDescription(desc);
        return b;
    }

    private Member makeMember(String name, String email, String phone, String address, MembershipType type, LocalDate joinDate) {
        Member m = new Member();
        m.setFullName(name);
        m.setEmail(email);
        m.setPhone(phone);
        m.setAddress(address);
        m.setMembershipType(type);
        m.setJoinDate(joinDate);
        m.setActive(true);
        return m;
    }
}
