package com.company.trackingagent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.company.trackingagent.entity.WindowEvent;

public interface WindowEventRepository extends JpaRepository<WindowEvent, Long> {

    Optional<WindowEvent> findFirstByEndedAtIsNull();

}