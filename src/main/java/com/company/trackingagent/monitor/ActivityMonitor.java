package com.company.trackingagent.monitor;

import com.company.trackingagent.model.ActivityState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import com.company.trackingagent.service.state.ActivityStateService;
import com.company.trackingagent.service.state.WindowStateService;
import com.company.trackingagent.model.ActivityStatus;
import com.company.trackingagent.windows.WindowsIdleMonitor;
import com.company.trackingagent.windows.WindowsWindowMonitor;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityMonitor {

    private final ActivityState activityState;
    private final ActivityStateService activityStateService;
    private final WindowsIdleMonitor windowsIdleMonitor;
    private final WindowsWindowMonitor windowsWindowMonitor;
    private final WindowStateService windowStateService;

    public void monitor() {

        log.info("Current Status : {} | Changed At : {}", activityState.getCurrentStatus(),
                activityState.getStatusChangedAt());

        long idleSeconds = windowsIdleMonitor.getIdleSeconds();
        String activeWindow = windowsWindowMonitor.getActiveWindowTitle();
        log.info("RAW WINDOW : {}", activeWindow);
        windowStateService.updateWindow(activeWindow);

        if (idleSeconds >= 60) {

            activityStateService.changeStatus(ActivityStatus.IDLE);

        } else {

            activityStateService.changeStatus(ActivityStatus.ACTIVE);

        }

        log.info("Windows Idle Time : {} seconds", idleSeconds);

    }
}