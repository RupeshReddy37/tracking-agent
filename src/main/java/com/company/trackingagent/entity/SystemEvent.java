package com.company.trackingagent.entity;

import java.time.LocalDateTime;

import com.company.trackingagent.converter.LocalDateTimeConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "system_event")
public class SystemEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "observed_at", nullable = false)
    @Convert(converter = LocalDateTimeConverter.class)
    private LocalDateTime observedAt;

    @Column(nullable = false)
    private boolean synced;

    @Column(name = "synced_at")
    @Convert(converter = LocalDateTimeConverter.class)
    private LocalDateTime syncedAt;
}
