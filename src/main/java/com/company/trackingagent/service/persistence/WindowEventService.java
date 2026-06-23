package com.company.trackingagent.service.persistence;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.company.trackingagent.entity.WindowEvent;
import com.company.trackingagent.model.ActiveWindowInfo;
import com.company.trackingagent.repository.WindowEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WindowEventService {

    private final WindowEventRepository windowEventRepository;
    // private final SyncQueueService syncQueueService;

    public Optional<WindowEvent> getCurrentOpenSession() {

        return windowEventRepository.findFirstByEndedAtIsNull();

    }

    public void closeCurrentSession() {

        Optional<WindowEvent> currentSession = getCurrentOpenSession();

        if (currentSession.isEmpty()) {
            return;
        }

        WindowEvent event = currentSession.get();

        LocalDateTime endedAt = LocalDateTime.now(ZoneOffset.UTC);
        if (endedAt.isBefore(event.getStartedAt())) {
            endedAt = event.getStartedAt();
        }

        event.setEndedAt(endedAt);

        windowEventRepository.save(event);

        log.info("WINDOW SESSION CLOSED : {}", event.getWindowTitle());

    }

    public void closeStaleSession() {

        Optional<WindowEvent> currentSession = getCurrentOpenSession();

        if (currentSession.isEmpty()) {
            return;
        }

        WindowEvent event = currentSession.get();

        LocalDateTime endedAt = LocalDateTime.now(ZoneOffset.UTC);
        if (endedAt.isBefore(event.getStartedAt())) {
            endedAt = event.getStartedAt();
        }

        event.setEndedAt(endedAt);

        windowEventRepository.save(event);

        log.info("STALE SESSION RECOVERED : {}", event.getWindowTitle());
    }

    public WindowEvent startNewSession(ActiveWindowInfo activeWindow) {

        WindowEvent event = new WindowEvent();

        event.setWindowTitle(activeWindow.getWindowTitle());
        event.setProcessName(activeWindow.getProcessName());
        event.setApplicationName(activeWindow.getApplicationName());
        event.setDocumentTitle(activeWindow.getDocumentTitle());
        event.setStartedAt(LocalDateTime.now(ZoneOffset.UTC));

        WindowEvent savedEvent = windowEventRepository.save(event);
        // syncQueueService.enqueueWindow(savedEvent.getId());

        log.info("WINDOW SESSION STARTED : {}", activeWindow.getWindowTitle());

        return savedEvent;

    }

    public void switchWindow(ActiveWindowInfo activeWindow) {

        closeCurrentSession();

        startNewSession(activeWindow);

    }

}
