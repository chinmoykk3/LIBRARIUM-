package com.librarium.controller.web;

import com.librarium.service.BookService;
import com.librarium.service.MemberService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchWebController {

    private final BookService bookService;
    private final MemberService memberService;

    public SearchWebController(BookService bookService, MemberService memberService) {
        this.bookService = bookService;
        this.memberService = memberService;
    }

    @GetMapping("/search")
    public String globalSearch(@RequestParam(defaultValue = "") String q, Model model) {
        String trimmed = q.trim();
        model.addAttribute("query", trimmed);
        if (trimmed.isEmpty()) {
            model.addAttribute("books", java.util.List.of());
            model.addAttribute("members", java.util.List.of());
        } else {
            model.addAttribute("books", bookService.searchBooks(trimmed, null).stream().limit(5).toList());
            model.addAttribute("members", memberService.searchMembers(trimmed, null).stream().limit(5).toList());
        }
        return "fragments/navbar :: searchResults";
    }
}
