package com.example.lambdanpe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class NpeController {

    private static final Logger log = LoggerFactory.getLogger(NpeController.class);

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "spring-boot-lambda-http-npe",
                "time", Instant.now().toString(),
                "npeEndpoint", "/trigger-npe"
        ));
    }

    @GetMapping("/trigger-npe")
    public ResponseEntity<Map<String, Object>> triggerNpe() {
        log.info("Received request to trigger test NullPointerException");

        String customerName = null;

        try {
            int length = customerName.length();
            return ResponseEntity.ok(Map.of("length", length));
        } catch (NullPointerException ex) {
            log.error("ERROR DevOpsAgentTestFailure: simulated NullPointerException in Spring Boot Lambda HTTP endpoint", ex);
            throw ex;
        }
    }
}
