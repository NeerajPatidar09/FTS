package com.lost.fts.alert.application;

import java.util.List;

import com.lost.fts.alert.infrastructure.persistence.AlertEntity;
import com.lost.fts.riskassessment.infrastructure.persistence.RiskAssessmentEntity;

public interface AlertGenerationService {

    List<AlertEntity> generateForAssessment(
            RiskAssessmentEntity assessment
    );
}
