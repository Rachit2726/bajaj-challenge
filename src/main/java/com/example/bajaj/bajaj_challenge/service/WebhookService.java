package com.example.bajaj.bajaj_challenge.service;

import com.example.bajaj.bajaj_challenge.dto.WebhookRequest;
import com.example.bajaj.bajaj_challenge.dto.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void startProcess() {
        try {
            // Step 1: Generate webhook
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            WebhookRequest request = new WebhookRequest(
                    "Rachit Kumar",
                    "22BCE2991",
                    "kashyaprachit027@gmail.com");

            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    url,
                    request,
                    WebhookResponse.class);

            WebhookResponse webhookResponse = response.getBody();
            if (webhookResponse == null) {
                System.out.println("❌ Failed to generate webhook!");
                return;
            }

            System.out.println("✅ Webhook generated: " + webhookResponse.getWebhook());
            System.out.println("✅ Access Token: " + webhookResponse.getAccessToken());

            // Step 2: Submit final query (Q1 in your case)
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitSolution(String webhookUrl, String accessToken) {
    String finalQuery = "SELECT p.amount AS SALARY, " +
            "CONCAT(e.first_name, ' ', e.last_name) AS NAME, " +
            "TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE, " +
            "d.department_name AS DEPARTMENT_NAME " +
            "FROM payments p " +
            "JOIN employee e ON p.emp_id = e.emp_id " +
            "JOIN department d ON e.department = d.department_id " +
            "WHERE DAY(p.payment_time) <> 1 " +
            "ORDER BY p.amount DESC LIMIT 1;";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // 🔑 Exactly as per requirement
    headers.set("Authorization", accessToken);

    Map<String, String> body = new HashMap<>();
    body.put("finalQuery", finalQuery);

    HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

    try {
        ResponseEntity<String> result = restTemplate.postForEntity(webhookUrl, entity, String.class);
        System.out.println("✅ Response: " + result.getStatusCode());
        System.out.println("✅ Body: " + result.getBody());
    } catch (org.springframework.web.client.HttpClientErrorException e) {
        System.err.println("❌ Error: " + e.getStatusCode());
        System.err.println("❌ Response Body: " + e.getResponseBodyAsString());
        System.err.println("❌ Headers: " + e.getResponseHeaders());
    } catch (Exception e) {
        e.printStackTrace();
    }
}

}
