package com.company.trackingagent.listener;

import org.springframework.stereotype.Component;

import com.company.trackingagent.service.persistence.ActivityEventService;
import com.company.trackingagent.service.persistence.WindowEventService;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShutdownListener {

    private final WindowEventService windowEventService;
    private final ActivityEventService activityEventService;

    @PreDestroy
    public void onShutdown() {

        log.info("APPLICATION SHUTDOWN DETECTED");

        windowEventService.closeCurrentSession();
        activityEventService.closeCurrentSession();

    }
}