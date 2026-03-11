package com.agrowmart.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class Fast2SmsService {

    private static final Logger log = LoggerFactory.getLogger(Fast2SmsService.class);

    @Value("${fast2sms.authorization}")
    private String apiKey;

    @Value("${fast2sms.base-url}")
    private String baseUrl;

    @Value("${fast2sms.sender_id:}")
    private String senderId;

    @Value("${fast2sms.template_id:}")
    private String templateId;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendOtp(String phone, String otpCode, String purpose) {

        log.info("=== Fast2SMS sendOtp called ===");

        String cleanPhone = phone.replaceAll("[^0-9]", "").trim();

        if (cleanPhone.length() != 10) {
            throw new IllegalArgumentException("Invalid Indian phone number");
        }

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authorization", apiKey);

            String json;

            // ===============================
            // USE DLT IF TEMPLATE ID EXISTS
            // ===============================
            if (templateId != null && !templateId.isBlank()) {

                log.info("Using DLT route");

                json = """
                {
                  "route": "dlt",
                  "sender_id": "%s",
                  "template_id": "%s",
                  "numbers": "%s",
                  "variables_values": "%s",
                  "flash": 0
                }
                """.formatted(senderId, templateId, cleanPhone, otpCode);

            } else {

                // ===============================
                // FALLBACK TO QUICK ROUTE
                // ===============================
                log.info("Using QCK route");

                json = """
                {
                  "route": "qck",
                  "message": "Your OTP is %s",
                  "language": "english",
                  "numbers": "%s"
                }
                """.formatted(otpCode, cleanPhone);
            }

            HttpEntity<String> entity = new HttpEntity<>(json, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(baseUrl, entity, String.class);

            log.info("Fast2SMS Status: {}", response.getStatusCode());
            log.info("Fast2SMS Response: {}", response.getBody());

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("SMS sending failed");
            }

        } catch (Exception e) {
            log.error("❌ Fast2SMS Error: {}", e.getMessage());
            throw new RuntimeException("Failed to send OTP");
        }
    }
}