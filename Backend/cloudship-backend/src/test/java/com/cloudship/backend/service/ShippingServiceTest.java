
package com.cloudship.backend.service;

import com.cloudship.backend.model.DeliveryZone;
import com.cloudship.backend.model.ShippingOption;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShippingServiceTest {

    private final ShippingService shippingService =
            new ShippingService();

    // Test 1: Verify correct volumetric weight calculation
    @Test
    void calculateVolumetricWeight_ShouldReturnCorrectWeight() {

        double result = shippingService.calculateVolumetricWeight(
                40, 30, 20);

        assertEquals(4.8, result, 0.0001);
    }

    // Test 2: Verify negative parcel dimensions are rejected
    @Test
    void calculateVolumetricWeight_ShouldRejectNegativeDimensions() {

        assertThrows(IllegalArgumentException.class, () ->
                shippingService.calculateVolumetricWeight(-10, 30, 20)
        );
    }

    // Test 3: Verify volumetric weight is used when greater
    @Test
    void calculateChargeableWeight_ShouldUseVolumetricWeight() {

        double result = shippingService.calculateChargeableWeight(
                3, 40, 30, 20);

        assertEquals(4.8, result, 0.0001);
    }

    // Test 4: Verify actual weight is used when greater
    @Test
    void calculateChargeableWeight_ShouldUseActualWeight() {

        double result = shippingService.calculateChargeableWeight(
                8, 40, 30, 20);

        assertEquals(8.0, result, 0.0001);
    }

    // Test 5: Verify Standard shipping price
    @Test
    void calculateShippingCost_ShouldReturnCorrectStandardPrice() {

        double result = shippingService.calculateShippingCost(
                4.8, "STANDARD");

        assertEquals(9.76, result, 0.0001);
    }

    // Test 6: Verify Express shipping price
    @Test
    void calculateShippingCost_ShouldReturnCorrectExpressPrice() {

        double result = shippingService.calculateShippingCost(
                4.8, "EXPRESS");

        assertEquals(16.60, result, 0.0001);
    }

    // Test 7: Verify Priority shipping price
    @Test
    void calculateShippingCost_ShouldReturnCorrectPriorityPrice() {

        double result = shippingService.calculateShippingCost(
                4.8, "PRIORITY");

        assertEquals(24.40, result, 0.0001);
    }

    // Test 8: Verify shipping comparison results
    @Test
    void compareShippingServices_ShouldReturnThreeOptionsInPriceOrder() {

        List<ShippingOption> options =
                shippingService.compareShippingServices(
                        3.0,
                        40.0,
                        30.0,
                        20.0
                );

        // Verify all three delivery services are returned
        assertEquals(3, options.size());

        // Standard: Cheapest service
        assertEquals("STANDARD", options.get(0).service());
        assertEquals(9.76, options.get(0).shippingCost(), 0.001);
        assertEquals(3, options.get(0).minimumDeliveryDays());
        assertEquals(5, options.get(0).maximumDeliveryDays());

        // Express: Second-cheapest service
        assertEquals("EXPRESS", options.get(1).service());
        assertEquals(16.60, options.get(1).shippingCost(), 0.001);
        assertEquals(1, options.get(1).minimumDeliveryDays());
        assertEquals(2, options.get(1).maximumDeliveryDays());

        // Priority: Fastest service
        assertEquals("PRIORITY", options.get(2).service());
        assertEquals(24.40, options.get(2).shippingCost(), 0.001);
        assertEquals(1, options.get(2).minimumDeliveryDays());
        assertEquals(1, options.get(2).maximumDeliveryDays());
    }

    // Test 9: Verify Northern Ireland destination surcharge
    @Test
    void calculateZoneAdjustedCost_ShouldApplyNorthernIrelandSurcharge() {

        double result = shippingService.calculateZoneAdjustedCost(
                4.8,
                "STANDARD",
                DeliveryZone.NORTHERN_IRELAND
        );

        assertEquals(13.76, result, 0.001);
    }

    // Test 10: Verify Scottish Highlands destination surcharge
    @Test
    void calculateZoneAdjustedCost_ShouldApplyHighlandsSurcharge() {

        double result = shippingService.calculateZoneAdjustedCost(
                4.8,
                "STANDARD",
                DeliveryZone.SCOTTISH_HIGHLANDS
        );

        assertEquals(15.76, result, 0.001);
    }

    // Test 11: Verify missing destinations are rejected
    @Test
    void calculateZoneAdjustedCost_ShouldRejectMissingDestination() {

        assertThrows(IllegalArgumentException.class, () ->
                shippingService.calculateZoneAdjustedCost(
                        4.8,
                        "STANDARD",
                        null
                )
        );
    }

    // Test 12: Verify destination-based shipping comparison
    @Test
    void compareShippingServices_ShouldApplyDestinationRules() {

        // Arrange and Act: Compare services for Northern Ireland
        List<ShippingOption> options =
                shippingService.compareShippingServices(
                        3.0,
                        40.0,
                        30.0,
                        20.0,
                        DeliveryZone.NORTHERN_IRELAND
                );

        // Verify all three services are returned
        assertEquals(3, options.size());

        // Standard: Base £9.76 + £4.00 destination surcharge
        assertEquals("STANDARD", options.get(0).service());
        assertEquals(13.76, options.get(0).shippingCost(), 0.001);
        assertEquals(4, options.get(0).minimumDeliveryDays());
        assertEquals(6, options.get(0).maximumDeliveryDays());

        // Express: Base £16.60 + £4.00 destination surcharge
        assertEquals("EXPRESS", options.get(1).service());
        assertEquals(20.60, options.get(1).shippingCost(), 0.001);
        assertEquals(2, options.get(1).minimumDeliveryDays());
        assertEquals(3, options.get(1).maximumDeliveryDays());

        // Priority: Base £24.40 + £4.00 destination surcharge
        assertEquals("PRIORITY", options.get(2).service());
        assertEquals(28.40, options.get(2).shippingCost(), 0.001);
        assertEquals(2, options.get(2).minimumDeliveryDays());
        assertEquals(2, options.get(2).maximumDeliveryDays());
    }
}
