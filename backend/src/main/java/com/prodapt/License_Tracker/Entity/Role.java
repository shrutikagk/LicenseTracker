package com.prodapt.License_Tracker.Entity;

public enum Role {
    // System Roles
    ADMIN("Admin", "Full system access"),
    USER("User", "Basic user access"),

    // Network Roles
    NETWORK_ADMIN("Network Admin", "Manage network devices and configurations"),
    NETWORK_ENGINEER("Network Engineer", "Monitor and maintain network infrastructure"),

    // Procurement Roles
    PROCUREMENT_OFFICER("Procurement Officer", "Manage license procurement and vendors"),
    PROCUREMENT_LEAD("Procurement Lead", "Lead procurement activities and forecasting"),

    // Compliance Roles
    COMPLIANCE_OFFICER("Compliance Officer", "Monitor license compliance and utilization"),
    COMPLIANCE_LEAD("Compliance Lead", "Lead compliance initiatives and reporting"),
    IT_AUDITOR("IT Auditor", "Audit system and license compliance"),
    AUDITOR("Auditor", "View-only access for auditing purposes"),

    // Operations Roles
    OPERATIONS_MANAGER("Operations Manager", "Manage device lifecycle and operations"),

    // Security Roles
    SECURITY_HEAD("Security Head", "Oversee security and audit logs"),

    // Product Roles
    PRODUCT_OWNER("Product Owner", "Product management and user training");

    private final String displayName;
    private final String description;

    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
