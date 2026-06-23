package com.company.trackingagent.service.persistence;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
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
    // private final SyncQueueService syncQueueService;

    public Optional<ActivityEvent> getCurrentOpenSession() {

        return activityEventRepository.findFirstByEndedAtIsNull();

    }

    public void closeCurrentSession() {
        closeCurrentSession(LocalDateTime.now(ZoneOffset.UTC));
    }

    public void closeCurrentSession(LocalDateTime endedAt) {

        Optional<ActivityEvent> currentSession =
                getCurrentOpenSession();

        if (currentSession.isEmpty()) {

            log.info("NO OPEN ACTIVITY SESSION FOUND");

            return;
        }

        ActivityEvent event = currentSession.get();

        if (endedAt.isBefore(event.getStartedAt())) {
            endedAt = event.getStartedAt();
        }

        event.setEndedAt(endedAt);

        activityEventRepository.save(event);

        log.info(
                "ACTIVITY SESSION CLOSED : id={} status={}",
                event.getId(),
                event.getStatus());

    }

    public ActivityEvent startNewSession(ActivityStatus status) {
        return startNewSession(
                status,
                LocalDateTime.now(ZoneOffset.UTC));
    }

    public ActivityEvent startNewSession(
            ActivityStatus status,
            LocalDateTime startedAt) {

        log.info("CREATING ACTIVITY SESSION : {}", status);

        ActivityEvent event = new ActivityEvent();

        event.setStatus(status.name());

        event.setStartedAt(startedAt);

        event.setEndedAt(null);

        event.setSynced(false);

        ActivityEvent savedEvent = activityEventRepository.save(event);

        // syncQueueService.enqueueActivity(savedEvent.getId());

        log.info("ACTIVITY SESSION SAVED : id={} status={}", savedEvent.getId(), savedEvent.getStatus());

        return savedEvent;

    }

    public void switchStatus(
            ActivityStatus status,
            LocalDateTime transitionStartedAt) {

        log.info("SWITCHING ACTIVITY STATUS TO : {}", status);

        closeCurrentSession(transitionStartedAt);

        startNewSession(status, transitionStartedAt);

    }

    public void closeStaleSession() {

        Optional<ActivityEvent> currentSession =
                getCurrentOpenSession();

        if (currentSession.isPresent()) {

            ActivityEvent event = currentSession.get();

            event.setEndedAt(LocalDateTime.now(ZoneOffset.UTC));

            activityEventRepository.save(event);

            log.info("STALE ACTIVITY SESSION RECOVERED : {}", event.getStatus());
            
        }
    }
}
