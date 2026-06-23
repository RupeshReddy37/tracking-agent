package com.company.trackingagent.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import com.company.trackingagent.entity.WindowEvent;

public interface WindowEventRepository extends JpaRepository<WindowEvent, Long> {

    Optional<WindowEvent> findFirstByEndedAtIsNull();

    List<WindowEvent> findBySyncedFalseAndEndedAtIsNotNullOrderByIdAsc(
            Pageable pageable);

}
