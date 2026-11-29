
package com.lost.fts.alert.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lost.fts.alert.infrastructure.persistence.AlertSeverity;
import com.lost.fts.alert.infrastructure.persistence.AlertStatus;
import com.lost.fts.alert.api.response.AlertResponse;
import com.lost.fts.rulemanagement.infrastructure.persistence.RuleDomain;

public interface AlertManagementService {

    Page<AlertResponse> search(
            AlertStatus status,
            AlertSeverity severity,
            RuleDomain domain,
            String assignedTo,
            Pageable pageable
    );

    AlertResponse getByRef(String alertRef);

    AlertResponse assign(String alertRef, String assignedTo);

    AlertResponse acknowledge(String alertRef);

    AlertResponse investigate(String alertRef);

    AlertResponse escalate(String alertRef);

    AlertResponse resolve(String alertRef, String resolutionCode);

    AlertResponse markFalsePositive(
            String alertRef,
            String resolutionCode
    );

    AlertResponse close(String alertRef);
}
