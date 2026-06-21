package com.company.trackingagent.service;

import org.springframework.stereotype.Service;

import com.company.trackingagent.model.ActivityStatus;
import com.company.trackingagent.service.persistence.ActivityEventService;
import com.company.trackingagent.service.persistence.WindowEventService;
import com.company.trackingagent.model.ActivityStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackerService {

    private final WindowEventService windowEventService;
    private final ActivityEventService activityEventService;
    

   public void start() {

    log.info("====================================");
    log.info("Tracker Service Initialization Started");

    windowEventService.closeStaleSession();
    activityEventService.closeStaleSession();

    // CREATE INITIAL ACTIVE SESSION
    activityEventService.startNewSession(ActivityStatus.ACTIVE);

    log.info("Tracker Service Started Successfully");
    log.info("====================================");
}
}