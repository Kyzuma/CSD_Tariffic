package com.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.service.ScheduledNotificationService;
import com.restservice.service.SettingService;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/setting")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Settings", description = "Manage system settings")
public class SettingController {

    private final SettingService settingService;
    private final ScheduledNotificationService scheduledNotificationService;

    public SettingController(SettingService settingService, ScheduledNotificationService scheduledNotificationService) {
        this.settingService = settingService;
        this.scheduledNotificationService = scheduledNotificationService;
    }

    @GetMapping("/schedulerinterval")
    @Operation(summary = "Get the notification scheduler interval")
    public ResponseEntity<String> getInterval() {
        return ResponseEntity.ok(settingService.getByKey("notification_days_in_advance").getSettingValue());
    }

    @PutMapping("/schedulerinterval")
    @Operation(summary = "Update the notification scheduler interval")
    public ResponseEntity<String> updateInterval(@RequestBody Map<String, String> request) {
        String days = request.get("days");
        if (days == null) {
            return ResponseEntity.badRequest().body("days is required");
        }
        settingService.updateOrCreate("notification_days_in_advance", days);
        scheduledNotificationService.updateInterval(Long.parseLong(days));
        return ResponseEntity
                .ok("Interval updated to " + days + " day(s). Next scheduled run will use the new interval.");
    }
}
