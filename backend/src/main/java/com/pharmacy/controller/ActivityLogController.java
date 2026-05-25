package com.pharmacy.controller;
import com.pharmacy.entity.ActivityLog;
import com.pharmacy.service.ActivityLogService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/activity") @CrossOrigin(origins = "http://localhost:8081")
public class ActivityLogController {
    private final ActivityLogService service;
    public ActivityLogController(ActivityLogService service) { this.service = service; }
    @GetMapping public List<ActivityLog> getRecent() { return service.getRecent(); }
}
