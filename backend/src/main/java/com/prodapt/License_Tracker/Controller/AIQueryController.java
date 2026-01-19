package com.prodapt.License_Tracker.Controller;

import com.prodapt.License_Tracker.DTO.AIQueryRequestDTO;
import com.prodapt.License_Tracker.DTO.AIQueryResponseDTO;
import com.prodapt.License_Tracker.Service.AIQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIQueryController {

    private final AIQueryService aiQueryService;

    public AIQueryController(AIQueryService aiQueryService) {
        this.aiQueryService = aiQueryService;
    }

    @PostMapping("/query")
    @PreAuthorize(
            "hasAnyAuthority('ROLE_ADMIN','ROLE_USER','ROLE_AUDITOR')"
    )
    public ResponseEntity<AIQueryResponseDTO> queryAI(
            @RequestBody AIQueryRequestDTO request
    ) {
        return ResponseEntity.ok(
                aiQueryService.processQuery(request.getPrompt())
        );
    }
}
