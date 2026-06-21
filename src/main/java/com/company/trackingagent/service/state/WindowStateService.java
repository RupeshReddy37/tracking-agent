package com.company.trackingagent.service.state;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.company.trackingagent.model.WindowState;
import com.company.trackingagent.service.persistence.WindowEventService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WindowStateService {

    private final WindowState windowState;
    private final WindowEventService windowEventService;

    public void updateWindow(String newWindowTitle) {
        if (newWindowTitle == null || newWindowTitle.isBlank()) {
            return;
        }

        if (windowState.getCurrentWindowTitle() != null && windowState.getCurrentWindowTitle().equals(newWindowTitle)) {
            return;
        }

        String oldWindow = windowState.getCurrentWindowTitle();

        windowState.setCurrentWindowTitle(newWindowTitle);

        windowState.setWindowChangedAt(LocalDateTime.now());
        windowEventService.switchWindow(newWindowTitle);

        log.info("WINDOW CHANGED : {} -> {}", oldWindow, newWindowTitle);
    }
}