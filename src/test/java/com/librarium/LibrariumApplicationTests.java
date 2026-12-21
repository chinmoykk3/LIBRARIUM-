package com.librarium;

import com.librarium.model.Book;
import com.librarium.model.Borrowing;
import com.librarium.model.Member;
import com.librarium.model.MembershipType;
import com.librarium.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:librarium_test;DB_CLOSE_DELAY=-1",
        "librarium.upload.dir=./target/test-uploads"
})
@AutoConfigureMockMvc
class LibrariumApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private BorrowingService borrowingService;

    @Autowired
    private FineService fineService;

    @Autowired
    private QrCodeService qrCodeService;

    @Autowired
    private ReportExportService reportExportService;

    @Autowired
    private SettingsService settingsService;

    @Test
    void contextLoadsAndSeededDataExists() {
        assertThat(bookService.getAllBooks()).isNotEmpty();
        assertThat(memberService.getAllMembers()).isNotEmpty();
        assertThat(fineService.getSummary().overdueCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void issueReturnAndDeleteProtectionFlow() {
        Book newBook = new Book();
        newBook.setTitle("Domain-Driven Design");
        newBook.setAuthor("Eric Evans");
        newBook.setCategory("Architecture");
        newBook.setIsbn("978-0321125217");
        newBook.setQuantity(2);
        Book savedBook = bookService.createBook(newBook, null);

        Member newMember = new Member();
        newMember.setFullName("Test Reader");
        newMember.setEmail("test.reader@librarium.local");
        newMember.setMembershipType(MembershipType.STANDARD);
        Member savedMember = memberService.createMember(newMember);

        Borrowing issued = borrowingService.issueBook(savedMember.getId(), savedBook.getId(), LocalDate.now().plusDays(7));
        assertThat(bookService.getBookById(savedBook.getId()).getAvailable()).isEqualTo(1);

        // Cannot delete book with borrowing history
        assertThatThrownBy(() -> bookService.deleteBook(savedBook.getId()))
                .isInstanceOf(IllegalStateException.class);

        Borrowing returned = borrowingService.returnBook(issued.getId());
        assertThat(returned.getReturnDate()).isEqualTo(LocalDate.now());
        assertThat(bookService.getBookById(savedBook.getId()).getAvailable()).isEqualTo(2);
    }

    @Test
    void qrAndReportExportsGenerateBytes() {
        Book first = bookService.getAllBooks().get(0);
        byte[] qr = qrCodeService.generatePng("http://localhost:8080/book/" + first.getId(), 200, 200);
        assertThat(qr).hasSizeGreaterThan(100);

        byte[] pdf = reportExportService.exportBooksPdf(bookService.getAllBooks(), settingsService.getSettings());
        assertThat(pdf).hasSizeGreaterThan(500);

        byte[] xlsx = reportExportService.exportBooksExcel(bookService.getAllBooks());
        assertThat(xlsx).hasSizeGreaterThan(500);
    }

    @Test
    void unauthenticatedRedirectsToLoginWhilePublicBookCardIsAccessible() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection());

        Long firstId = bookService.getAllBooks().get(0).getId();
        mockMvc.perform(get("/book/" + firstId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/books/" + firstId + "/qr"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void authenticatedAdminCanRenderPagesAndExports() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/books")).andExpect(status().isOk());
        mockMvc.perform(get("/members")).andExpect(status().isOk());
        mockMvc.perform(get("/borrowings")).andExpect(status().isOk());
        mockMvc.perform(get("/fines")).andExpect(status().isOk());
        mockMvc.perform(get("/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/activity")).andExpect(status().isOk());
        mockMvc.perform(get("/settings")).andExpect(status().isOk());
        mockMvc.perform(get("/reports/export/pdf?type=books")).andExpect(status().isOk());
        mockMvc.perform(get("/reports/export/excel?type=borrowings")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentCannotAccessAdminSettings() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/settings")).andExpect(status().isForbidden());
    }
}
