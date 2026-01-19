package com.prodapt.License_Tracker.DTO;

public class LifecycleUpdateRequestDTO {

    private String lifecycle; // ACTIVE / MAINTENANCE / OBSOLETE / DECOMMISSIONED
    private String note;

    public String getLifecycle() {
        return lifecycle;
    }

    public void setLifecycle(String lifecycle) {
        this.lifecycle = lifecycle;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
