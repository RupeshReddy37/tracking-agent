package com.company.trackingagent.service.state;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.company.trackingagent.model.ActivityState;
import com.company.trackingagent.model.ActivityStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityStateService {

    private final ActivityState activityState;

    public void changeStatus(ActivityStatus newStatus) {

        if (activityState.getCurrentStatus() == newStatus) {
            return;
        }

        ActivityStatus oldStatus = activityState.getCurrentStatus();

        activityState.setCurrentStatus(newStatus);
        activityState.setStatusChangedAt(LocalDateTime.now());

        log.info("STATE CHANGED : {} -> {}", oldStatus, newStatus);
    }
}