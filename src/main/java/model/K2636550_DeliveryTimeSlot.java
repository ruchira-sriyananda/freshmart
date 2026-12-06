package model;

public enum K2636550_DeliveryTimeSlot {
    MORNING_8_12("08:00 AM - 12:00 PM"),
    AFTERNOON_12_4("12:00 PM - 04:00 PM"),
    EVENING_4_8("04:00 PM - 08:00 PM");

    private final String displayName;

    K2636550_DeliveryTimeSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
