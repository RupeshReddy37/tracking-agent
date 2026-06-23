package com.company.trackingagent.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.trackingagent.entity.SyncQueue;

public interface SyncQueueRepository extends JpaRepository<SyncQueue, Long> {

    List<SyncQueue> findTop100ByStatusOrderByIdAsc(String status);

}