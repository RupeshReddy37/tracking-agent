package com.company.trackingagent.monitor;

import com.company.trackingagent.collector.IdleCollector;
import com.company.trackingagent.collector.WindowCollector;
import com.company.trackingagent.model.ActiveWindowInfo;
import com.company.trackingagent.state.AgentState;
import com.company.trackingagent.state.AgentStateManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityMonitor {

    private final AgentStateManager agentStateManager;
    private final WindowCollector windowCollector;
    private final IdleCollector idleCollector;

    public void monitor() {

        ActiveWindowInfo activeWindow = windowCollector.collect();
        long idleSeconds = idleCollector.collect();
        log.info("RAW WINDOW : {}", activeWindow.getWindowTitle());

        agentStateManager.update(activeWindow, idleSeconds);

        AgentState agentState = agentStateManager.getAgentState();
        log.info("Current Status : {} | Changed At : {}", agentState.getCurrentActivityStatus(),
                agentState.getSessionStartTime());
        log.info("Windows Idle Time : {} seconds", idleSeconds);

    }
}
