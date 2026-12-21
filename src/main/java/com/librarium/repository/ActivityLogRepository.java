package com.librarium.repository;

import com.librarium.model.ActivityLog;
import com.librarium.model.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop10ByOrderByCreatedAtDesc();
    List<ActivityLog> findAllByOrderByCreatedAtDesc();
    List<ActivityLog> findAllByTypeOrderByCreatedAtDesc(ActivityType type);
}
