package com.lost.fts.alert.application.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class LoggingAlertNotificationHandler
        implements AlertNotificationHandler {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAlertNotificationHandler.class);

    @Override
    public void handle(String eventType, JsonNode payload) {

        log.info(
                "Alert notification event received. type={}, alertRef={}, severity={}",
                eventType,
                payload.path("alertRef").asText(),
                payload.path("severity").asText()
        );
    }
}