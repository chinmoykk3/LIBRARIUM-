package com.librarium.controller.web;

import com.librarium.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Controller
public class NotificationWebController {

    private final NotificationService notificationService;

    public NotificationWebController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/notifications/{id}/read")
    public String markRead(
            @PathVariable Long id,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            @RequestHeader(value = "Referer", required = false) String referer,
            Model model) {
        notificationService.markAsRead(id);
        if ("true".equalsIgnoreCase(hxRequest)) {
            model.addAttribute("notifications", notificationService.getLatestNotifications());
            model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount());
            return "fragments/navbar :: notificationDropdownContent";
        }
        return "redirect:" + (referer != null ? referer : "/dashboard");
    }

    @PostMapping("/notifications/mark-all-read")
    public String markAllRead(
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            @RequestHeader(value = "Referer", required = false) String referer,
            Model model) {
        notificationService.markAllAsRead();
        if ("true".equalsIgnoreCase(hxRequest)) {
            model.addAttribute("notifications", notificationService.getLatestNotifications());
            model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount());
            return "fragments/navbar :: notificationDropdownContent";
        }
        return "redirect:" + (referer != null ? referer : "/dashboard");
    }
}
