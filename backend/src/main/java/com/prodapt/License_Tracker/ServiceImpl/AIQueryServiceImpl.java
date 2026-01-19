package com.prodapt.License_Tracker.ServiceImpl;

import com.prodapt.License_Tracker.AI.AIIntentResolver;
import com.prodapt.License_Tracker.AI.AIPromptRouter;
import com.prodapt.License_Tracker.AI.GeminiClient;
import com.prodapt.License_Tracker.DTO.AIQueryResponseDTO;
import com.prodapt.License_Tracker.Entity.Device;
import com.prodapt.License_Tracker.Entity.DeviceLicense;
import com.prodapt.License_Tracker.Entity.License;
import com.prodapt.License_Tracker.Repository.DeviceLicenseRepo;
import com.prodapt.License_Tracker.Repository.DeviceRepo;
import com.prodapt.License_Tracker.Repository.LicenseRepo;
import com.prodapt.License_Tracker.Service.AIQueryService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIQueryServiceImpl implements AIQueryService {

    private final AIPromptRouter router;
    private final AIIntentResolver aiIntentResolver;
    private final GeminiClient geminiClient;

    private final LicenseRepo licenseRepo;
    private final DeviceRepo deviceRepo;
    private final DeviceLicenseRepo deviceLicenseRepo;

    // ✅ ONLY ONE CORRECT CONSTRUCTOR
    public AIQueryServiceImpl(
            AIPromptRouter router,
            AIIntentResolver aiIntentResolver,
            GeminiClient geminiClient,
            LicenseRepo licenseRepo,
            DeviceRepo deviceRepo,
            DeviceLicenseRepo deviceLicenseRepo
    ) {
        this.router = router;
        this.aiIntentResolver = aiIntentResolver;
        this.geminiClient = geminiClient;
        this.licenseRepo = licenseRepo;
        this.deviceRepo = deviceRepo;
        this.deviceLicenseRepo = deviceLicenseRepo;
    }

    @Override
    public AIQueryResponseDTO processQuery(String prompt) {

        // 🧠 1. AI-based intent detection
        String intent = aiIntentResolver.resolveIntent(prompt);

        // 🔁 2. Rule-based fallback
        if (intent == null || "UNKNOWN".equals(intent)) {
            intent = router.detectIntent(prompt);
        }

        AIQueryResponseDTO response = new AIQueryResponseDTO();
        response.setIntent(intent);

        switch (intent) {

            case "LICENSE_SUMMARY":
                response.setData(
                        Map.of(
                                "Delhi", "2 expiring licenses",
                                "Bangalore", "1 expired, 5 nearing capacity"
                        )
                );
                response.setRecommendations(
                        List.of("Prioritize renewals in Bangalore")
                );
                break;

            case "RENEWAL_FORECAST":
                response.setData(
                        Map.of(
                                "PAN Threat Intel", "₹2,00,000",
                                "SWI Core", "₹3,50,000",
                                "Total", "₹5,50,000"
                        )
                );
                response.setRecommendations(
                        List.of("Allocate renewal budget in advance")
                );
                break;

            case "TRAINING_CHECKLIST":
                response.setData(
                        Map.of(
                                "Checklist",
                                List.of(
                                        "How to add device",
                                        "How to assign license",
                                        "How to decommission device",
                                        "How to generate reports"
                                ).toString()
                        )
                );
                response.setRecommendations(
                        List.of("Conduct onboarding workshop")
                );
                break;

            // ===================== EXPIRING LICENSES =====================
            case "EXPIRING_LICENSES":

                int days = extractDays(prompt);
                LocalDate today = LocalDate.now();
                LocalDate endDate = today.plusDays(days);

                List<License> expiringLicenses =
                        licenseRepo.findByValidToBetween(today, endDate);

                Map<String, String> expiringMap = new HashMap<>();

                for (License l : expiringLicenses) {
                    long daysLeft =
                            ChronoUnit.DAYS.between(today, l.getValidTo());
                    expiringMap.put(
                            l.getLicenseKey(),
                            "Expires in " + daysLeft + " days"
                    );
                }

                response.setData(expiringMap);
                response.setRecommendations(
                        expiringLicenses.isEmpty()
                                ? List.of("No immediate renewals required")
                                : List.of("Initiate renewal process immediately")
                );
                break;

            // ===================== NON-COMPLIANT DEVICES =====================
            case "NON_COMPLIANT_DEVICES":

                Map<String, String> nonCompliant = new HashMap<>();
                today = LocalDate.now();

                for (Device device : deviceRepo.findAll()) {

                    List<DeviceLicense> assignments =
                            deviceLicenseRepo.findByDevice_DeviceId(
                                    device.getDeviceId()
                            );

                    if (assignments.isEmpty()) {
                        nonCompliant.put(
                                device.getDeviceId(),
                                "No license assigned"
                        );
                        continue;
                    }

                    boolean hasValidLicense = assignments.stream()
                            .anyMatch(dl ->
                                    dl.getLicense()
                                            .getValidTo()
                                            .isAfter(today)
                            );

                    if (!hasValidLicense) {
                        nonCompliant.put(
                                device.getDeviceId(),
                                "All assigned licenses expired"
                        );
                    }
                }

                response.setData(nonCompliant);
                response.setRecommendations(
                        nonCompliant.isEmpty()
                                ? List.of("All devices are compliant")
                                : List.of("Assign or renew licenses immediately")
                );
                break;

            // ===================== LICENSE USAGE =====================
            case "LICENSE_USAGE":

                Map<String, String> usageMap = new HashMap<>();

                licenseRepo.findAll().forEach(license -> {

                    long used =
                            deviceLicenseRepo.countByLicense_LicenseId(
                                    license.getLicenseId()
                            );

                    int max = license.getMaxUsage();
                    int percent = (int) ((used * 100.0) / max);

                    String status =
                            used > max
                                    ? "OVER-ALLOCATED ❌ (" + used + "/" + max + ")"
                                    : percent >= 80
                                    ? "NEARING CAPACITY ⚠ (" + used + "/" + max + ")"
                                    : "OK ✅ (" + used + "/" + max + ")";

                    usageMap.put(license.getLicenseKey(), status);
                });

                response.setData(usageMap);
                response.setRecommendations(
                        List.of("Review over-allocated and high-usage licenses")
                );
                break;

            // ===================== DEVICE RISK =====================
            case "DEVICE_RISK":

                Map<String, String> riskMap = new HashMap<>();
                today = LocalDate.now();

                deviceRepo.findAll().forEach(device -> {

                    int riskScore = 0;

                    List<DeviceLicense> assignments =
                            deviceLicenseRepo.findByDevice_DeviceId(
                                    device.getDeviceId()
                            );

                    if (assignments.isEmpty()) riskScore += 50;

                    boolean hasValid = assignments.stream()
                            .anyMatch(dl ->
                                    dl.getLicense()
                                            .getValidTo()
                                            .isAfter(today)
                            );

                    if (!assignments.isEmpty() && !hasValid)
                        riskScore += 40;

                    if ("OBSOLETE".equals(device.getStatus().name()))
                        riskScore += 30;

                    if ("DECOMMISSIONED".equals(device.getStatus().name()))
                        riskScore += 100;

                    String level =
                            riskScore >= 70 ? "HIGH RISK ❌" :
                                    riskScore >= 40 ? "MEDIUM RISK ⚠" :
                                            "LOW RISK ✅";

                    riskMap.put(
                            device.getDeviceId(),
                            level + " (Score: " + riskScore + ")"
                    );
                });

                response.setData(riskMap);
                response.setRecommendations(
                        List.of("Prioritize remediation for HIGH RISK devices")
                );
                break;

            default:
                response.setSummary("Unable to understand the request.");
                response.setRecommendations(
                        List.of("Please rephrase your query")
                );
                return response;
        }

        // ===================== GEMINI SUMMARY (SAFE) =====================
        // 🔥 Only use Gemini for ANALYTICAL intents
        if (List.of(
                "LICENSE_SUMMARY",
                "RENEWAL_FORECAST",
                "TRAINING_CHECKLIST"
        ).contains(intent)) {

            try {
                String explanation = geminiClient.askGemini(
                        """
                        Explain the following information clearly for business users.
                        Keep it short and actionable.
                        """,
                        response.getData().toString()
                );

                if (explanation != null && !explanation.isBlank()) {
                    response.setSummary(explanation);
                }
            } catch (Exception ignored) {
                // Never break main logic
            }
        }
        return response;
    }

    // 🔢 Extract days from prompt (default 15)
    private int extractDays(String prompt) {
        if (prompt == null) return 15;
        for (String word : prompt.split(" ")) {
            if (word.matches("\\d+")) {
                return Integer.parseInt(word);
            }
        }
        return 15;
    }
}
