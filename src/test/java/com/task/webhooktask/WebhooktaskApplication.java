package com.task.webhooktask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhooktaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhooktaskApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void runTask() {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Generate Webhook request
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = new HashMap<>();
        body.put("name", "Your Name");          // 🔹 Replace with your name
        body.put("regNo", "22BKT0159");         // 🔹 Replace with your RegNo
        body.put("email", "youremail@gmail.com"); // 🔹 Replace with your email

        Map<String, Object> response = restTemplate.postForObject(url, body, Map.class);

        if (response == null || !response.containsKey("webhook") || !response.containsKey("accessToken")) {
            System.out.println("❌ Failed to generate webhook");
            return;
        }

        String webhook = (String) response.get("webhook");
        String token = (String) response.get("accessToken");

        System.out.println("✅ Webhook: " + webhook);
        System.out.println("✅ Token: " + token);

        // 2. Decide SQL Query (Question 1 since RegNo ends with odd digit 9)
        String finalQuery =
                "SELECT department, COUNT(*) AS total_students " +
                "FROM students " +
                "GROUP BY department " +
                "ORDER BY total_students DESC;";

        // 3. Submit final query
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        Map<String, String> finalBody = new HashMap<>();
        finalBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(finalBody, headers);

        String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
        String submitResponse = restTemplate.postForObject(submitUrl, entity, String.class);

        System.out.println("✅ Final Query Submitted. Response: " + submitResponse);
    }
}
