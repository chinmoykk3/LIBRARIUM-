package com.librarium.controller.web;

import com.librarium.model.LibrarySettings;
import com.librarium.service.SettingsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SettingsWebController {

    private final SettingsService settingsService;

    public SettingsWebController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/settings")
    public String settingsPage(Model model) {
        model.addAttribute("settingsForm", settingsService.getSettings());
        return "settings/index";
    }

    @PostMapping("/settings")
    public String updateSettings(
            @ModelAttribute("settingsForm") LibrarySettings settingsForm,
            RedirectAttributes redirectAttributes) {
        settingsService.updateSettings(settingsForm);
        redirectAttributes.addFlashAttribute("successMessage", "Library settings updated successfully.");
        return "redirect:/settings";
    }
}
