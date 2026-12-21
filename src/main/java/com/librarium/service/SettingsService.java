package com.librarium.service;

import com.librarium.model.ActivityType;
import com.librarium.model.LibrarySettings;
import com.librarium.repository.LibrarySettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {

    private final LibrarySettingsRepository settingsRepository;
    private final ActivityService activityService;

    public SettingsService(LibrarySettingsRepository settingsRepository, ActivityService activityService) {
        this.settingsRepository = settingsRepository;
        this.activityService = activityService;
    }

    @Transactional
    public LibrarySettings getSettings() {
        return settingsRepository.findById(1L).orElseGet(() -> {
            LibrarySettings defaults = new LibrarySettings();
            defaults.setId(1L);
            return settingsRepository.save(defaults);
        });
    }

    @Transactional
    public LibrarySettings updateSettings(LibrarySettings updated) {
        LibrarySettings current = getSettings();
        current.setLibraryName(updated.getLibraryName());
        current.setLibraryEmail(updated.getLibraryEmail());
        current.setLibraryPhone(updated.getLibraryPhone());
        current.setLibraryAddress(updated.getLibraryAddress());
        current.setBorrowDays(updated.getBorrowDays());
        current.setFinePerDay(updated.getFinePerDay());
        current.setMaxBooksPerMember(updated.getMaxBooksPerMember());
        if (updated.getCurrencySymbol() != null && !updated.getCurrencySymbol().isBlank()) {
            current.setCurrencySymbol(updated.getCurrencySymbol().trim());
        }
        LibrarySettings saved = settingsRepository.save(current);
        activityService.log("Settings Updated", "Library policies and configuration were updated.", ActivityType.SETTINGS);
        return saved;
    }
}
