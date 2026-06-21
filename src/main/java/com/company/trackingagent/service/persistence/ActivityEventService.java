package com.company.trackingagent.service.persistence;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.company.trackingagent.entity.ActivityEvent;
import com.company.trackingagent.model.ActivityStatus;
import com.company.trackingagent.repository.ActivityEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityEventService {

    private final ActivityEventRepository activityEventRepository;

    public Optional<ActivityEvent> getCurrentOpenSession() {

        return activityEventRepository.findFirstByEndedAtIsNull();

    }

    public void closeCurrentSession() {

        Optional<ActivityEvent> currentSession =
                getCurrentOpenSession();

        if (currentSession.isEmpty()) {

            log.info("NO OPEN ACTIVITY SESSION FOUND");

            return;
        }

        ActivityEvent event = currentSession.get();

        event.setEndedAt(LocalDateTime.now());

        activityEventRepository.save(event);

        log.info(
                "ACTIVITY SESSION CLOSED : id={} status={}",
                event.getId(),
                event.getStatus());

    }

    public ActivityEvent startNewSession(ActivityStatus status) {

        log.info("CREATING ACTIVITY SESSION : {}", status);

        ActivityEvent event = new ActivityEvent();

        event.setStatus(status.name());

        event.setStartedAt(LocalDateTime.now());

        event.setEndedAt(null);

        event.setSynced(false);

        ActivityEvent savedEvent =
                activityEventRepository.save(event);

        log.info(
                "ACTIVITY SESSION SAVED : id={} status={}",
                savedEvent.getId(),
                savedEvent.getStatus());

        return savedEvent;

    }

    public void switchStatus(ActivityStatus status) {

        log.info("SWITCHING ACTIVITY STATUS TO : {}", status);

        closeCurrentSession();

        startNewSession(status);

    }

    public void closeStaleSession() {

        Optional<ActivityEvent> currentSession =
                getCurrentOpenSession();

        if (currentSession.isPresent()) {

            ActivityEvent event = currentSession.get();

            event.setEndedAt(LocalDateTime.now());

            activityEventRepository.save(event);

            log.info(
                    "STALE ACTIVITY SESSION RECOVERED : {}",
                    event.getStatus());
        }
    }
}