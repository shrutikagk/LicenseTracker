package com.prodapt.License_Tracker.DTO;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class LicenseRequestDTO {

    @NotBlank
    private String licenseId;    // REQUIRED

    @NotBlank
    private String licenseKey;

    @NotBlank
    private String vendorName;

    @NotBlank
    private String softwareName;

    @NotBlank
    private String licenseType;

    @NotNull
    private LocalDate validFrom;

    @NotNull
    private LocalDate validTo;

    @Positive
    private int maxUsage;

	public String getLicenseId() {
		return licenseId;
	}

	public void setLicenseId(String licenseId) {
		this.licenseId = licenseId;
	}

	public String getLicenseKey() {
		return licenseKey;
	}

	public void setLicenseKey(String licenseKey) {
		this.licenseKey = licenseKey;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getSoftwareName() {
		return softwareName;
	}

	public void setSoftwareName(String softwareName) {
		this.softwareName = softwareName;
	}

	public String getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}

	public LocalDate getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(LocalDate validFrom) {
		this.validFrom = validFrom;
	}

	public LocalDate getValidTo() {
		return validTo;
	}

	public void setValidTo(LocalDate validTo) {
		this.validTo = validTo;
	}

	public int getMaxUsage() {
		return maxUsage;
	}

	public void setMaxUsage(int maxUsage) {
		this.maxUsage = maxUsage;
	}

    
}
