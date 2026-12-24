
package com.cloudship.backend.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryDateServiceTest {

    private final DeliveryDateService deliveryDateService =
            new DeliveryDateService();

    // Test 1: Verify working-day calculation
    @Test
    void calculateDeliveryDate_ShouldCountWorkingDays() {

        LocalDate dispatchDate = LocalDate.of(2026, 12, 14);

        LocalDate result =
                deliveryDateService.calculateDeliveryDate(
                        dispatchDate, 3
                );

        assertEquals(LocalDate.of(2026, 12, 17), result);
    }

    // Test 2: Verify weekends are excluded
    @Test
    void calculateDeliveryDate_ShouldSkipWeekends() {

        LocalDate dispatchDate = LocalDate.of(2026, 12, 18);

        LocalDate result =
                deliveryDateService.calculateDeliveryDate(
                        dispatchDate, 2
                );

        assertEquals(LocalDate.of(2026, 12, 22), result);
    }

    // Test 3: Reject a missing dispatch date
    @Test
    void calculateDeliveryDate_ShouldRejectNullDate() {

        assertThrows(IllegalArgumentException.class, () ->
                deliveryDateService.calculateDeliveryDate(
                        null, 3
                )
        );
    }

    // Test 4: Reject invalid delivery periods
    @Test
    void calculateDeliveryDate_ShouldRejectInvalidWorkingDays() {

        assertThrows(IllegalArgumentException.class, () ->
                deliveryDateService.calculateDeliveryDate(
                        LocalDate.of(2026, 12, 14),
                        0
                )
        );
    }
}
