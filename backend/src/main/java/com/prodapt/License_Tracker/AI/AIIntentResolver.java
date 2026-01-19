package com.prodapt.License_Tracker.AI;

import org.springframework.stereotype.Component;

@Component
public class AIIntentResolver {

    private final GeminiClient geminiClient;

    public AIIntentResolver(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public String resolveIntent(String prompt) {

        String systemPrompt =
                """
                You are an intent classifier for a License Management system.
                Return ONLY one of these values:
    
                LICENSE_SUMMARY
                EXPIRING_LICENSES
                RENEWAL_FORECAST
                NON_COMPLIANT_DEVICES
                LICENSE_USAGE
                DEVICE_RISK
                TRAINING_CHECKLIST
                UNKNOWN
                """;

        String result = geminiClient.askGemini(systemPrompt, prompt);

        if (result == null) return "UNKNOWN";

        result = result.toUpperCase();

        // Defensive cleanup
        if (result.contains("EXPIRING")) return "EXPIRING_LICENSES";
        if (result.contains("SUMMARY")) return "LICENSE_SUMMARY";
        if (result.contains("FORECAST")) return "RENEWAL_FORECAST";
        if (result.contains("NON")) return "NON_COMPLIANT_DEVICES";
        if (result.contains("USAGE")) return "LICENSE_USAGE";
        if (result.contains("RISK")) return "DEVICE_RISK";
        if (result.contains("TRAINING")) return "TRAINING_CHECKLIST";

        return "UNKNOWN";
    }
}
