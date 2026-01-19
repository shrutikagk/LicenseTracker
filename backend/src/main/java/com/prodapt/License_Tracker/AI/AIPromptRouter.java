package com.prodapt.License_Tracker.AI;

import org.springframework.stereotype.Component;

@Component
public class AIPromptRouter {

    public String detectIntent(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            return "UNKNOWN";
        }

        String p = prompt.toLowerCase().trim();

        // ✅ EXPIRING LICENSES (robust)
        if (
                p.matches(".*licen[sc]e[s]?.*(expire|expiring|expiry).*") ||
                        p.matches(".*(expire|expiring|expiry).*licen[sc]e[s]?.*")
        ) {
            return "EXPIRING_LICENSES";
        }

        // License summary
        if (p.contains("summarize") && p.contains("license")) {
            return "LICENSE_SUMMARY";
        }

        // Forecast / renewals
        if (p.contains("forecast") || p.contains("renewal")) {
            return "RENEWAL_FORECAST";
        }

        // Training
        if (p.contains("training") || p.contains("checklist")) {
            return "TRAINING_CHECKLIST";
        }
        if (
                p.contains("non") && p.contains("compliant") ||
                        p.contains("non-compliant") ||
                        (p.contains("device") && p.contains("expired"))
        ) {
            return "NON_COMPLIANT_DEVICES";
        }
        if (
                p.contains("license") &&
                        (p.contains("usage") || p.contains("utilization") || p.contains("over"))
        ) {
            return "LICENSE_USAGE";
        }
        if (
                p.contains("risk") ||
                        (p.contains("device") && p.contains("health"))
        ) {
            return "DEVICE_RISK";
        }




        return "UNKNOWN";
    }
}
