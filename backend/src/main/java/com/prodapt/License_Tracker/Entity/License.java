package com.prodapt.License_Tracker.Entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "licenses")
public class License {

    @Id
    @Column(name = "license_id", nullable = false, unique = true)
    private String licenseId;   // MANUAL ID

    @Column(nullable = false, unique = true)
    private String licenseKey;

    private String vendorName;
    private String softwareName;

    @Enumerated(EnumType.STRING)
    private LicenseType licenseType;

    private LocalDate validFrom;
    private LocalDate validTo;

    private int maxUsage;
    private int currentUsage;

    @Enumerated(EnumType.STRING)
    private LicenseStatus status;
    
    @OneToMany(
    	    mappedBy = "license",
    	    cascade = CascadeType.ALL,
    	    orphanRemoval = true
    	)
    	private List<DeviceLicense> deviceLicense = new ArrayList<>();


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

	public LicenseType getLicenseType() {
		return licenseType;
	}

	public void setLicenseType(LicenseType licenseType) {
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

	public int getCurrentUsage() {
		return currentUsage;
	}

	public void setCurrentUsage(int currentUsage) {
		this.currentUsage = currentUsage;
	}

	public LicenseStatus getStatus() {
		return status;
	}

	public void setStatus(LicenseStatus status) {
		this.status = status;
	}

}
