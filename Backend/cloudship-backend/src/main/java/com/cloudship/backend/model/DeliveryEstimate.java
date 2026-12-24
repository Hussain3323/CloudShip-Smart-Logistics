
package com.cloudship.backend.model;

import java.time.LocalDate;

public record DeliveryEstimate(
        String service,
        double shippingCost,
        int minimumDeliveryDays,
        int maximumDeliveryDays,
        LocalDate earliestDeliveryDate,
        LocalDate latestDeliveryDate
) {
}
