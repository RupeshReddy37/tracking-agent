package com.company.trackingagent.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TrackerService {

    public void start() {

        log.info("====================================");
        log.info("Tracker Service Initialization Started");
        log.info("Tracker Service Started Successfully");
        log.info("====================================");

    }
}