package com.example.bajajchallenge;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Map;

@SpringBootApplication
public class BajajChallengeApplication {
    public static void main(String[] args) {
        SpringApplication.run(BajajChallengeApplication.class, args);
    }

    @Bean
    public WebClient webClient() {
        return WebClient.builder().build();
    }
}

@Component
class Runner {

    private final WebClient webClient;

    public Runner(WebClient webClient) {
        this.webClient = webClient;
    }

    private final String baseUrl = "https://bfhldevapigw.healthrx.co.in/hiring";
    private final String generateWebhookPath = "/generateWebHook/JAVA";
    private final String secretKey = "MySuperSecretKey123456789012345678";
    private final String name = "Your Name";
    private final String regNo = "YourRegNo";
    private final String email = "your.email@example.com";

    @PostConstruct
    public void runChallenge() {
        try {
            Map<String, String> requestBody = Map.of(
                    "name", name,
                    "regNo", regNo,
                    "email", email
            );

            System.out.println("🔹 Sending POST request to generate webhook...");
            Map response = webClient.post()
                    .uri(baseUrl + generateWebhookPath)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            System.out.println("✅ Webhook Response: " + response);

            String webhookUrl = (String) response.get("webhookUrl");
            String task = (String) response.get("task");

            System.out.println("\n📘 Task: " + task);
            System.out.println("📩 Webhook: " + webhookUrl);

            String sqlSolution = "SELECT * FROM students WHERE marks > 80;";

            Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
            String jwt = Jwts.builder()
                    .setSubject("BajajChallenge")
                    .claim("name", name)
                    .claim("regNo", regNo)
                    .claim("email", email)
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();

            System.out.println("\n🔐 JWT: " + jwt);

            Map<String, String> payload = Map.of("sql", sqlSolution);

            String result = webClient.post()
                    .uri(webhookUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            System.out.println("\n🎯 Submission Result: " + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
