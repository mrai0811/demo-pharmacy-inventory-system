package com.pharmacy.repository;
import com.pharmacy.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop20ByOrderByCreatedAtDesc();
    List<ActivityLog> findByEntityTypeOrderByCreatedAtDesc(String entityType);
}
