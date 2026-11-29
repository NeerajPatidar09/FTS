package com.lost.fts.alert.application.notification;

import tools.jackson.databind.JsonNode;

public interface AlertNotificationHandler {

    void handle(String eventType, JsonNode payload);
}