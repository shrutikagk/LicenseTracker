package com.prodapt.License_Tracker.AI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String MODEL = "gemini-2.5-flash-lite";

    private final RestTemplate restTemplate = new RestTemplate();

    public String askGemini(String prompt, String s) {

        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                        + MODEL +
                        ":generateContent?key=" + apiKey;

        Map<String, Object> body =
                Map.of(
                        "contents", List.of(
                                Map.of(
                                        "parts", List.of(
                                                Map.of("text", prompt)
                                        )
                                )
                        )
                );

        try {
            Map<?, ?> response =
                    restTemplate.postForObject(url, body, Map.class);

            // Safely extract text
            return (String)
                    ((Map<?, ?>)
                            ((Map<?, ?>)
                                    ((List<?>) response.get("candidates"))
                                            .get(0))
                                    .get("content"))
                            .get("parts")
                            .toString();

        } catch (Exception e) {
            return null;
        }
    }
}
