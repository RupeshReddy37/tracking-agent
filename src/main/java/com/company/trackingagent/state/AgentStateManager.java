package com.company.trackingagent.state;

import com.company.trackingagent.model.ActivityStatus;
import com.company.trackingagent.processor.ActivityProcessor;
import com.company.trackingagent.processor.WindowProcessor;
import com.company.trackingagent.processor.WindowProcessor.WindowChangeResult;
import com.company.trackingagent.service.state.ActivityStateService;
import com.company.trackingagent.service.state.WindowStateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentStateManager {

    private final WindowStateService windowStateService;
    private final ActivityStateService activityStateService;
    private final WindowProcessor windowProcessor;
    private final ActivityProcessor activityProcessor;
    private AgentState agentState = new AgentState();

    public void update(String activeWindowTitle, long idleSeconds) {
        // Process window change
        WindowChangeResult windowResult = windowProcessor.process(agentState.getCurrentWindow(), activeWindowTitle);
        boolean windowChanged = windowResult.isChanged();
        String newWindow = windowResult.getNewWindow();

        // Process activity status change
        ActivityStatus newActivityStatus = activityProcessor.process(idleSeconds, agentState.getCurrentActivityStatus());
        boolean activityChanged = !newActivityStatus.equals(agentState.getCurrentActivityStatus());

        // Update state and services if changed
        if (windowChanged) {
            windowStateService.updateWindow(newWindow);
            log.info("WINDOW CHANGED : {} -> {}", agentState.getCurrentWindow(), newWindow);
            agentState.setCurrentWindow(newWindow);
        }

        if (activityChanged) {
            activityStateService.changeStatus(newActivityStatus);
            log.info("ACTIVITY STATUS CHANGED : {} -> {}", agentState.getCurrentActivityStatus(), newActivityStatus);
            agentState.setCurrentActivityStatus(newActivityStatus);
        }

        // Update idle status (derived from idleSeconds)
        boolean currentIdleStatus = idleSeconds >= 60;
        if (currentIdleStatus != agentState.isCurrentIdleStatus()) {
            agentState.setCurrentIdleStatus(currentIdleStatus);
        }

        // Update session start time if window changed or if activity became active
        if (windowChanged || (activityChanged && newActivityStatus == ActivityStatus.ACTIVE)) {
            agentState.setSessionStartTime(LocalDateTime.now());
            log.info("New session started at {}", agentState.getSessionStartTime());
        }
    }

    public AgentState getAgentState() {
        return agentState;
    }
}