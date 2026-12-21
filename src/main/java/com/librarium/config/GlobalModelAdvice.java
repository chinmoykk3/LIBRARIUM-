package com.librarium.config;

import com.librarium.model.AppUser;
import com.librarium.model.LibrarySettings;
import com.librarium.model.Notification;
import com.librarium.repository.AppUserRepository;
import com.librarium.service.NotificationService;
import com.librarium.service.SettingsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

    private final SettingsService settingsService;
    private final NotificationService notificationService;
    private final AppUserRepository userRepository;

    public GlobalModelAdvice(
            SettingsService settingsService,
            NotificationService notificationService,
            AppUserRepository userRepository) {
        this.settingsService = settingsService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @ModelAttribute("librarySettings")
    public LibrarySettings librarySettings() {
        return settingsService.getSettings();
    }

    @ModelAttribute("notifications")
    public List<Notification> notifications() {
        return notificationService.getLatestNotifications();
    }

    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount() {
        return notificationService.getUnreadCount();
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return userRepository.findByUsernameIgnoreCase(authentication.getName()).orElse(null);
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
