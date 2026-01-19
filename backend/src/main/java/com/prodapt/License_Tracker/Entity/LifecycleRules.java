package com.prodapt.License_Tracker.Entity;

public class LifecycleRules {

    public static boolean isValid(DeviceStatus oldStatus, DeviceStatus newStatus) {
        return switch (oldStatus) {
            case ACTIVE ->
                    newStatus == DeviceStatus.MAINTENANCE || newStatus == DeviceStatus.OBSOLETE;

            case MAINTENANCE ->
                    newStatus == DeviceStatus.ACTIVE || newStatus == DeviceStatus.OBSOLETE;

            case OBSOLETE ->
                    newStatus == DeviceStatus.DECOMMISSIONED;

            case DECOMMISSIONED ->
                    false;
        };
    }
}
