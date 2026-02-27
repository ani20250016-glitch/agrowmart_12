package com.agrowmart.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class Fast2SmsService {

    private static final Logger log = LoggerFactory.getLogger(Fast2SmsService.class);

    @Value("${fast2sms.authorization}")
    private String authorization;

    @Value("${fast2sms.sender_id:AGROMART}")
    private String senderId;

    @Value("${fast2sms.base-url:https://www.fast2sms.com/dev/bulkV2}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendOtp(String phone, String otpCode, String purpose) {

        log.info("=== Fast2SMS sendOtp called ===");
        log.info("Purpose: {}", purpose);

        // Clean phone number
        String cleanPhone = phone.replaceAll("[^0-9]", "").trim();

        if (cleanPhone.length() != 10 || !cleanPhone.matches("^[6-9]\\d{9}$")) {
            log.error("Invalid phone format: {}", phone);
            throw new IllegalArgumentException("Invalid Indian phone number");
        }

        try {
            // Prepare form data
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("route", "otp");
            formData.add("numbers", cleanPhone);
            formData.add("variables_values", otpCode);
            formData.add("flash", "0");

           
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authorization", authorization);

            String json = """
            {
              "route": "dlt",
              "sender_id": "AGROMART",
              "message": "Your OTP is %s",
              "variables_values": "%s",
              "flash": 0,
              "numbers": "%s"
            }
            """.formatted(otpCode, otpCode, cleanPhone);

            HttpEntity<String> entity = new HttpEntity<>(json, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(baseUrl, entity, String.class);
            
            
           

            log.info("Fast2SMS Status: {}", response.getStatusCode());
            log.info("Fast2SMS Response: {}", response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("✅ OTP sent successfully to {}", cleanPhone);
            } else {
                log.error("❌ Failed to send OTP: {}", response.getBody());
            }

        } catch (Exception e) {
            log.error("❌ Fast2SMS error for {}: {}", cleanPhone, e.getMessage());
            log.info("DEV FALLBACK → OTP {} for {}", otpCode, cleanPhone);
        }
    }
}