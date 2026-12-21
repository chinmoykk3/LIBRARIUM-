package com.librarium.controller.web;

import com.librarium.model.Book;
import com.librarium.service.BookService;
import com.librarium.service.QrCodeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookWebController {

    private final BookService bookService;
    private final QrCodeService qrCodeService;

    public BookWebController(BookService bookService, QrCodeService qrCodeService) {
        this.bookService = bookService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/books")
    public String listBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {
        model.addAttribute("books", bookService.searchBooks(q, category));
        model.addAttribute("categories", bookService.getAllCategories());
        model.addAttribute("query", q != null ? q : "");
        model.addAttribute("selectedCategory", category != null ? category : "");
        if ("true".equalsIgnoreCase(hxRequest)) {
            return "books/index :: bookTableFragment";
        }
        return "books/index";
    }

    @PostMapping("/books/save")
    public String saveBook(
            @RequestParam(required = false) Long id,
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam String category,
            @RequestParam String isbn,
            @RequestParam Integer quantity,
            @RequestParam(required = false) Integer available,
            @RequestParam(required = false) Integer publishedYear,
            @RequestParam(required = false) String shelfLocation,
            @RequestParam(required = false) String description,
            @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
            RedirectAttributes redirectAttributes) {
        try {
            Book form = new Book();
            form.setTitle(title);
            form.setAuthor(author);
            form.setCategory(category);
            form.setIsbn(isbn);
            form.setQuantity(quantity);
            form.setAvailable(available);
            form.setPublishedYear(publishedYear);
            form.setShelfLocation(shelfLocation);
            form.setDescription(description);

            if (id == null) {
                bookService.createBook(form, coverFile);
                redirectAttributes.addFlashAttribute("successMessage", "Book \"" + title + "\" added to catalog.");
            } else {
                bookService.updateBook(id, form, coverFile);
                redirectAttributes.addFlashAttribute("successMessage", "Book \"" + title + "\" updated.");
            }
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book removed from catalog.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @GetMapping("/book/{id}")
    public String publicBookPage(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "books/public";
    }

    @GetMapping(value = "/books/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> bookQrCode(@PathVariable Long id, HttpServletRequest request) {
        bookService.getBookById(id); // verify book exists
        String baseUrl = request.getScheme() + "://" + request.getServerName()
                + ((request.getServerPort() == 80 || request.getServerPort() == 443) ? "" : ":" + request.getServerPort());
        String bookUrl = baseUrl + "/book/" + id;
        byte[] png = qrCodeService.generatePng(bookUrl, 260, 260);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }
}
