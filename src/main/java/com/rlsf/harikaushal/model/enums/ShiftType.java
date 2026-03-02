package com.rlsf.harikaushal.model.enums;

public enum ShiftType {
    FOUR_HOUR(4, "4 Hour Shift"),
    SIX_HOUR(6, "6 Hour Shift"),
    WHOLE_DAY(12, "Whole Day Shift");

    private final int hours;
    private final String description;

    ShiftType(int hours, String description) {
        this.hours = hours;
        this.description = description;
    }

    public int getHours() {
        return hours;
    }

    public String getDescription() {
        return description;
    }
}
