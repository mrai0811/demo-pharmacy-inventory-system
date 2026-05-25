package com.pharmacy.service;
import com.pharmacy.entity.ActivityLog;
import com.pharmacy.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ActivityLogService {
    private final ActivityLogRepository repo;
    public ActivityLogService(ActivityLogRepository repo) { this.repo = repo; }

    public void log(String action, String entityType, String entityName, String details) {
        repo.save(new ActivityLog(action, entityType, entityName, details));
    }

    public List<ActivityLog> getRecent() {
        return repo.findTop20ByOrderByCreatedAtDesc();
    }
}
