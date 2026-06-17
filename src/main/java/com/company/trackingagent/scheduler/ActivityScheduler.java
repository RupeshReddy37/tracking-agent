package com.company.trackingagent.scheduler;

import com.company.trackingagent.monitor.ActivityMonitor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityScheduler {

    private final ActivityMonitor activityMonitor;

    @Scheduled(fixedRate = 5000)
    public void execute() {

        log.info("Activity Scheduler Triggered");

        activityMonitor.monitor();

    }
}