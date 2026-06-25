package com.company.trackingagent.scheduler;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.company.trackingagent.config.TrackingProperties;
import com.company.trackingagent.service.persistence.ActivityEventService;
import com.company.trackingagent.service.persistence.WindowEventService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocalDataRetentionScheduler {

    private final TrackingProperties trackingProperties;
    private final WindowEventService windowEventService;
    private final ActivityEventService activityEventService;

    @Scheduled(initialDelay = 300000, fixedDelay = 21600000)
    public void execute() {

        long retentionDays = Math.max(
                1,
                trackingProperties.getSync().getRetentionDaysAfterSync());

        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC)
                .minusDays(retentionDays);

        long deletedWindowEvents = windowEventService.deleteSyncedBefore(cutoff);
        long deletedActivityEvents = activityEventService.deleteSyncedBefore(cutoff);

        if (deletedWindowEvents > 0 || deletedActivityEvents > 0) {
            log.info("Deleted synced local events older than {} days: window={}, activity={}",
                    retentionDays,
                    deletedWindowEvents,
                    deletedActivityEvents);
        }
    }
}
