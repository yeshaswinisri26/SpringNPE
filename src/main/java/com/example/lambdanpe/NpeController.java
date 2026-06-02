package com.example.lambdanpe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    public ResponseEntity<Map<String, Object>> triggerNpe(
            @RequestParam(value = "customerName", defaultValue = "defaultCustomer") String customerName) {

        try {
        int length = customerName.length();
        log.info("Processed customerName with length: {}", length);
        return ResponseEntity.ok(Map.of(
                "customerName", customerName,
                "length", length,
                "status", "OK"
        ));
    }
}
