// package com.company.trackingagent.service.persistence;

// import java.time.LocalDateTime;
// import java.util.List;

// import org.springframework.stereotype.Service;

// import com.company.trackingagent.entity.SyncQueue;
// import com.company.trackingagent.repository.SyncQueueRepository;

// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// @Slf4j
// @Service
// @RequiredArgsConstructor
// public class SyncQueueService {

//     private final SyncQueueRepository syncQueueRepository;

//     public void enqueueWindow(Long windowEventId) {

//         SyncQueue queue = new SyncQueue();

//         queue.setEntityType("WINDOW");
//         queue.setEntityId(windowEventId);
//         queue.setStatus("PENDING");
//         queue.setRetryCount(0);
//         queue.setCreatedAt(LocalDateTime.now());

//         syncQueueRepository.save(queue);

//         log.info("WINDOW EVENT ADDED TO SYNC QUEUE : {}", windowEventId);
//     }

//     public void enqueueActivity(Long activityEventId) {

//         SyncQueue queue = new SyncQueue();

//         queue.setEntityType("ACTIVITY");
//         queue.setEntityId(activityEventId);
//         queue.setStatus("PENDING");
//         queue.setRetryCount(0);
//         queue.setCreatedAt(LocalDateTime.now());

//         syncQueueRepository.save(queue);

//         log.info("ACTIVITY EVENT ADDED TO SYNC QUEUE : {}", activityEventId);
//     }

//     public List<SyncQueue> getPendingRecords() {

//         return syncQueueRepository
//                 .findTop100ByStatusOrderByIdAsc(
//                         "PENDING");
//     }

//     public void markSuccess(SyncQueue queue) {

//         queue.setStatus("SYNCED");

//         syncQueueRepository.save(queue);

//         log.info("SYNC COMPLETED : Queue Id {}", queue.getId());
//     }

//     public void incrementRetry(SyncQueue queue) {

//         queue.setRetryCount(queue.getRetryCount() + 1);

//         syncQueueRepository.save(queue);

//         log.info("SYNC RETRY COUNT UPDATED : Queue Id {} Retry {}", queue.getId(), queue.getRetryCount());
//     }
// }