package com.company.trackingagent.service.persistence;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.company.trackingagent.entity.WindowEvent;
import com.company.trackingagent.repository.WindowEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class WindowEventService {

    private final WindowEventRepository windowEventRepository;

    public Optional<WindowEvent> getCurrentOpenSession() {

        return windowEventRepository.findFirstByEndedAtIsNull();

    }

    public void closeCurrentSession() {

        Optional<WindowEvent> currentSession = getCurrentOpenSession();

        if (currentSession.isEmpty()) {
            return;
        }

        WindowEvent event = currentSession.get();

        event.setEndedAt(LocalDateTime.now());

        windowEventRepository.save(event);

        log.info("WINDOW SESSION CLOSED : {}", event.getWindowTitle());

    }

    public void closeStaleSession() {

        Optional<WindowEvent> currentSession = getCurrentOpenSession();

        if (currentSession.isEmpty()) {
            return;
        }

        WindowEvent event = currentSession.get();

        event.setEndedAt(LocalDateTime.now());

        windowEventRepository.save(event);

        log.info("STALE SESSION RECOVERED : {}", event.getWindowTitle());
    }

    public WindowEvent startNewSession(String windowTitle) {

        WindowEvent event = new WindowEvent();

        event.setWindowTitle(windowTitle);
        event.setStartedAt(LocalDateTime.now());

        WindowEvent savedEvent = windowEventRepository.save(event);

        log.info("WINDOW SESSION STARTED : {}", windowTitle);

        return savedEvent;

    }

    public void switchWindow(String windowTitle) {

        closeCurrentSession();

        startNewSession(windowTitle);

    }

}