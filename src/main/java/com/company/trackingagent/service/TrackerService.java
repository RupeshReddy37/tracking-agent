package com.company.trackingagent.service;

import org.springframework.stereotype.Service;

import com.company.trackingagent.service.persistence.WindowEventService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackerService {

    private final WindowEventService windowEventService;

    public void start() {

        log.info("====================================");
        log.info("Tracker Service Initialization Started");

        // Recover any previously open session
        windowEventService.closeStaleSession();

        log.info("Tracker Service Started Successfully");
        log.info("====================================");
    }
}