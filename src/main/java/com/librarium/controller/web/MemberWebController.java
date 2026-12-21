package com.librarium.controller.web;

import com.librarium.model.Member;
import com.librarium.model.MembershipType;
import com.librarium.service.MemberService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class MemberWebController {

    private final MemberService memberService;

    public MemberWebController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/members")
    public String listMembers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) MembershipType type,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {
        model.addAttribute("members", memberService.searchMembers(q, type));
        model.addAttribute("membershipTypes", MembershipType.values());
        model.addAttribute("query", q != null ? q : "");
        model.addAttribute("selectedType", type);
        if ("true".equalsIgnoreCase(hxRequest)) {
            return "members/index :: memberTableFragment";
        }
        return "members/index";
    }

    @PostMapping("/members/save")
    public String saveMember(
            @RequestParam(required = false) Long id,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            @RequestParam(defaultValue = "STANDARD") MembershipType membershipType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate joinDate,
            @RequestParam(defaultValue = "true") boolean active,
            RedirectAttributes redirectAttributes) {
        try {
            Member form = new Member();
            form.setFullName(fullName);
            form.setEmail(email);
            form.setPhone(phone);
            form.setAddress(address);
            form.setMembershipType(membershipType);
            form.setJoinDate(joinDate != null ? joinDate : LocalDate.now());
            form.setActive(active);

            if (id == null) {
                memberService.createMember(form);
                redirectAttributes.addFlashAttribute("successMessage", "Member " + fullName + " added.");
            } else {
                memberService.updateMember(id, form);
                redirectAttributes.addFlashAttribute("successMessage", "Member " + fullName + " updated.");
            }
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/delete")
    public String deleteMember(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            memberService.deleteMember(id);
            redirectAttributes.addFlashAttribute("successMessage", "Member removed.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }
}
