
package com.cloudship.backend.service;

import com.cloudship.backend.model.DeliveryEstimate;
import com.cloudship.backend.model.DeliveryZone;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShippingEstimateServiceTest {

    private final ShippingEstimateService estimateService =
            new ShippingEstimateService(
                    new ShippingService(),
                    new DeliveryDateService()
            );

    // Test 1: Verify price and dates for Northern Ireland
    @Test
    void estimateShippingDates_ShouldReturnCorrectEstimates() {

        List<DeliveryEstimate> estimates =
                estimateService.estimateShippingDates(
                        3.0,
                        40.0,
                        30.0,
                        20.0,
                        DeliveryZone.NORTHERN_IRELAND,
                        LocalDate.of(2026, 12, 14)
                );

        assertEquals(3, estimates.size());

        // Standard: £13.76, 4-6 working days
        DeliveryEstimate standard = estimates.get(0);

        assertEquals("STANDARD", standard.service());
        assertEquals(13.76, standard.shippingCost(), 0.001);
        assertEquals(
                LocalDate.of(2026, 12, 18),
                standard.earliestDeliveryDate()
        );
        assertEquals(
                LocalDate.of(2026, 12, 22),
                standard.latestDeliveryDate()
        );

        // Express: £20.60, 2-3 working days
        DeliveryEstimate express = estimates.get(1);

        assertEquals("EXPRESS", express.service());
        assertEquals(20.60, express.shippingCost(), 0.001);
        assertEquals(
                LocalDate.of(2026, 12, 16),
                express.earliestDeliveryDate()
        );
        assertEquals(
                LocalDate.of(2026, 12, 17),
                express.latestDeliveryDate()
        );

        // Priority: £28.40, 2 working days
        DeliveryEstimate priority = estimates.get(2);

        assertEquals("PRIORITY", priority.service());
        assertEquals(28.40, priority.shippingCost(), 0.001);
        assertEquals(
                LocalDate.of(2026, 12, 16),
                priority.earliestDeliveryDate()
        );
        assertEquals(
                LocalDate.of(2026, 12, 16),
                priority.latestDeliveryDate()
        );
    }

    // Test 2: Reject missing dispatch dates
    @Test
    void estimateShippingDates_ShouldRejectMissingDispatchDate() {

        assertThrows(IllegalArgumentException.class, () ->
                estimateService.estimateShippingDates(
                        3.0,
                        40.0,
                        30.0,
                        20.0,
                        DeliveryZone.UK_MAINLAND,
                        null
                )
        );
    }
}
