package com.wastemgmt.model;

/** Lifecycle of an illegal dumping report: PENDING -> VERIFIED -> RESOLVED, or PENDING -> REJECTED. */
public enum ReportStatus {
    PENDING("Pending"),
    VERIFIED("Verified"),
    RESOLVED("Resolved"),
    REJECTED("Rejected");

    private final String displayName;

    ReportStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransitionTo(ReportStatus next) {
        return switch (this) {
            case PENDING -> next == VERIFIED || next == REJECTED;
            case VERIFIED -> next == RESOLVED;
            case RESOLVED, REJECTED -> false;
        };
    }
}
