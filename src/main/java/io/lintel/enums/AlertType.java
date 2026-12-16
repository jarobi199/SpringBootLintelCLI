package io.lintel.enums;

public enum AlertType {
    PHASE_OVER_BUDGET("Phase Over Budget"),
    DEPENDENCY_ORDER("Dependency Order"),
    OVERDUE_TASK("Overdue Task");

    private final String displayName;

    AlertType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
