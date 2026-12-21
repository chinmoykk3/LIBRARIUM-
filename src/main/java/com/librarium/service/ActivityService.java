package com.librarium.service;

import com.librarium.model.ActivityLog;
import com.librarium.model.ActivityType;
import com.librarium.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Transactional
    public ActivityLog log(String title, String message, ActivityType type) {
        return activityLogRepository.save(new ActivityLog(title, message, type));
    }

    public List<ActivityLog> getRecentActivities() {
        return activityLogRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<ActivityLog> getAllActivities(ActivityType type) {
        if (type == null) {
            return activityLogRepository.findAllByOrderByCreatedAtDesc();
        }
        return activityLogRepository.findAllByTypeOrderByCreatedAtDesc(type);
    }
}
