package com.lost.fts.alert.application;

import java.util.List;

import com.lost.fts.alert.api.response.AlertEscalationResponse;

public interface AlertEscalationQueryService {

    List<AlertEscalationResponse> getHistory(String alertRef);
}