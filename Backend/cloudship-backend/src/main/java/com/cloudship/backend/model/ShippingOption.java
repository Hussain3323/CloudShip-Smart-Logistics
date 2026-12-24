
package com.cloudship.backend.model;

public record ShippingOption(
        String service,
        double shippingCost,
        int minimumDeliveryDays,
        int maximumDeliveryDays
) {
}
