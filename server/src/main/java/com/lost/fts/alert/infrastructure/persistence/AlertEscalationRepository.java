package com.lost.fts.alert.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertEscalationRepository
        extends JpaRepository<AlertEscalationEntity, Long> {

    List<AlertEscalationEntity> findByAlertIdOrderByEscalatedAtDesc(
            Long alertId
    );

    long countByAlertId(Long alertId);
}