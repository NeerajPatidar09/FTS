// package com.lost.fts.alert.infrastructure.persistence;

// import java.util.List;
// import java.util.Optional;

// import org.springframework.data.jpa.repository.JpaRepository;

// public interface AlertRepository extends JpaRepository<AlertEntity, Long> {

//     Optional<AlertEntity> findByAlertRef(String alertRef);
//     boolean existsByDeduplicationKey(String deduplicationKey);
//     Optional<AlertEntity> findByDeduplicationKey(String deduplicationKey);

//     List<AlertEntity> findByStatusOrderByCreatedAtAsc(AlertStatus status);

//     List<AlertEntity> findByAssignedToAndStatus(String assignedTo, AlertStatus status);

// }

package com.lost.fts.alert.infrastructure.persistence;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

public interface AlertRepository extends JpaRepository<AlertEntity, Long>, JpaSpecificationExecutor<AlertEntity> {

    Optional<AlertEntity> findByAlertRef(String alertRef);

    boolean existsByDeduplicationKey(String deduplicationKey);

    Optional<AlertEntity> findByDeduplicationKey(String deduplicationKey);

    List<AlertEntity> findBySlaDueAtBeforeAndStatusIn(Instant currentTime, Collection<AlertStatus> statuses);

    long countByStatus(AlertStatus status);

    long countBySeverity(AlertSeverity severity);

    long countByDomain(RuleDomain domain);

    long countBySlaDueAtBeforeAndStatusIn(Instant currentTime, Collection<AlertStatus> statuses);
}
