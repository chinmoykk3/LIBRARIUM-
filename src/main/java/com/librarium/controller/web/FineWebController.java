package com.librarium.controller.web;

import com.librarium.service.FineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FineWebController {

    private final FineService fineService;

    public FineWebController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping("/fines")
    public String finesPage(Model model) {
        model.addAttribute("fines", fineService.syncAndGetAllFines());
        model.addAttribute("summary", fineService.getSummary());
        return "fines/index";
    }

    @PostMapping("/fines/{id}/pay")
    public String payFine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            fineService.payFine(id);
            redirectAttributes.addFlashAttribute("successMessage", "Fine payment recorded successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/fines";
    }
}
