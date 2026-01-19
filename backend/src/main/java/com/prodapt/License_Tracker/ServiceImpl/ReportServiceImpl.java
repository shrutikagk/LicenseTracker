package com.prodapt.License_Tracker.ServiceImpl;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.prodapt.License_Tracker.Entity.*;
import com.prodapt.License_Tracker.Repository.*;
import com.prodapt.License_Tracker.Service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final LicenseRepo licenseRepo;
    private final DeviceLicenseRepo deviceLicenseRepo;
    private final AuditLogRepo auditLogRepo;

    public ReportServiceImpl(
            LicenseRepo licenseRepo,
            DeviceLicenseRepo deviceLicenseRepo,
            AuditLogRepo auditLogRepo) {
        this.licenseRepo = licenseRepo;
        this.deviceLicenseRepo = deviceLicenseRepo;
        this.auditLogRepo = auditLogRepo;
    }

    // ---------------- LICENSE EXPIRY ----------------
    @Override
    public void generateLicenseExpiryReport(HttpServletResponse response) {
        writePdf(response, "License Expiry Report", table -> {
            table.addCell("License ID");
            table.addCell("Software");
            table.addCell("Expiry Date");
            table.addCell("Days Remaining");

            for (License l : licenseRepo.findAll()) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), l.getValidTo());
                table.addCell(l.getLicenseId());
                table.addCell(l.getSoftwareName());
                table.addCell(l.getValidTo().toString());
                table.addCell(String.valueOf(days));
            }
        });
    }

    // ---------------- LICENSE USAGE ----------------
    @Override
    public void generateLicenseUsageReport(HttpServletResponse response) {
        writePdf(response, "License Usage Report", table -> {
            table.addCell("License ID");
            table.addCell("Software");
            table.addCell("Max Usage");
            table.addCell("Current Usage");

            for (License l : licenseRepo.findAll()) {
                table.addCell(l.getLicenseId());
                table.addCell(l.getSoftwareName());
                table.addCell(String.valueOf(l.getMaxUsage()));
                table.addCell(String.valueOf(l.getCurrentUsage()));
            }
        });
    }

    // ---------------- DEVICE ↔ LICENSE ----------------
    @Override
    public void generateDeviceLicenseReport(HttpServletResponse response) {
        writePdf(response, "Device License Report", table -> {
            table.addCell("Device ID");
            table.addCell("License ID");
            table.addCell("Status");

            for (DeviceLicense dl : deviceLicenseRepo.findAll()) {
                table.addCell(dl.getDevice().getDeviceId());
                table.addCell(dl.getLicense().getLicenseId());
                table.addCell(dl.getStatus().name());
            }
        });
    }

    // ---------------- AUDIT ----------------
    @Override
    public void generateAuditReport(HttpServletResponse response) {
        writePdf(response, "Audit Log Report", table -> {
            table.addCell("User");
            table.addCell("Entity");
            table.addCell("Action");
            table.addCell("Time");

            for (AuditLog a : auditLogRepo.findAll()) {
                table.addCell(a.getUsername());
                table.addCell(a.getEntityType().name());
                table.addCell(a.getAction().name());
                table.addCell(a.getTimestamp().toString());
            }
        });
    }

    // ---------------- COMMON PDF ----------------
    private void writePdf(HttpServletResponse response, String title,
                          PdfTableWriter writer) {

        try {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=" + title + ".pdf");

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            document.add(new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph("Generated on: " + LocalDate.now()));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(4);
            writer.write(table);

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed");
        }
    }

    @FunctionalInterface
    interface PdfTableWriter {
        void write(PdfPTable table);
    }
}
