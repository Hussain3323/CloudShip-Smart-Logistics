
package com.cloudship.backend.model;

public enum DeliveryZone {

    UK_MAINLAND("UK Mainland", 0.00, 0),

    NORTHERN_IRELAND("Northern Ireland", 4.00, 1),

    SCOTTISH_HIGHLANDS("Scottish Highlands", 6.00, 2),

    INTERNATIONAL("International Zone", 15.00, 4);

    private final String displayName;
    private final double surcharge;
    private final int additionalDeliveryDays;

    DeliveryZone(
            String displayName,
            double surcharge,
            int additionalDeliveryDays) {

        this.displayName = displayName;
        this.surcharge = surcharge;
        this.additionalDeliveryDays = additionalDeliveryDays;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getSurcharge() {
        return surcharge;
    }

    public int getAdditionalDeliveryDays() {
        return additionalDeliveryDays;
    }
}
