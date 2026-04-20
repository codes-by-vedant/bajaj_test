package com.example.webhook_app1;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookAppApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(WebhookAppApplication.class, args);
    }

    @Override
    public void run(String... args) {

        RestTemplate restTemplate = new RestTemplate();

        try {
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> request = new HashMap<>();
            request.put("name", "John Doe");
            request.put("regNo", "REG12347");
            request.put("email", "john@example.com");

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, request, Map.class);

            Map body = response.getBody();

            String webhookUrl = (String) body.get("webhook");
            String accessToken = (String) body.get("accessToken");

            System.out.println("Webhook: " + webhookUrl);
            System.out.println("Token: " + accessToken);

            // dummy query (replace later)
            String finalQuery = "SELECT e1.emp_id, e1.first_name, e1.last_name, d.department_name, COUNT(e2.emp_id) AS younger_employees_count FROM employee e1 JOIN department d ON e1.department = d.department_id LEFT JOIN employee e2 ON e1.department = e2.department AND e2.dob > e1.dob GROUP BY e1.emp_id, e1.first_name, e1.last_name, d.department_name ORDER BY e1.emp_id DESC;";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Response: " + submitResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}