package com.prodapt.License_Tracker.Service;

import com.prodapt.License_Tracker.DTO.AIQueryResponseDTO;

public interface AIQueryService {

    AIQueryResponseDTO processQuery(String prompt);
}
