package com.prodapt.License_Tracker.Service;

import jakarta.servlet.http.HttpServletResponse;

public interface ReportService {

    void generateLicenseExpiryReport(HttpServletResponse response);

    void generateLicenseUsageReport(HttpServletResponse response);

    void generateDeviceLicenseReport(HttpServletResponse response);

    void generateAuditReport(HttpServletResponse response);
}
