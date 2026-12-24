
package com.cloudship.backend.service;

import com.cloudship.backend.model.DeliveryZone;
import com.cloudship.backend.model.ShippingOption;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ShippingService {

    // Method 1: Calculate volumetric weight
    public double calculateVolumetricWeight(
            double length,
            double width,
            double height) {

        if (!Double.isFinite(length)
                || !Double.isFinite(width)
                || !Double.isFinite(height)
                || length <= 0
                || width <= 0
                || height <= 0) {

            throw new IllegalArgumentException(
                    "Parcel dimensions must be positive, finite numbers.");
        }

        double volumetricWeight =
                (length * width * height) / 5000.0;

        if (!Double.isFinite(volumetricWeight)
                || volumetricWeight <= 0) {

            throw new IllegalArgumentException(
                    "Calculated volumetric weight is outside the supported range.");
        }

        return volumetricWeight;
    }

    // Method 2: Calculate chargeable weight
    public double calculateChargeableWeight(
            double actualWeight,
            double length,
            double width,
            double height) {

        if (!Double.isFinite(actualWeight)
                || actualWeight <= 0) {

            throw new IllegalArgumentException(
                    "Actual weight must be a positive, finite number.");
        }

        double volumetricWeight =
                calculateVolumetricWeight(length, width, height);

        return Math.max(actualWeight, volumetricWeight);
    }

    // Method 3: Calculate shipping cost
    public double calculateShippingCost(
            double chargeableWeight,
            String serviceType) {

        if (!Double.isFinite(chargeableWeight)
                || chargeableWeight <= 0) {

            throw new IllegalArgumentException(
                    "Chargeable weight must be a positive, finite number.");
        }

        if (serviceType == null || serviceType.isBlank()) {

            throw new IllegalArgumentException(
                    "Delivery service must be provided.");
        }

        double baseCharge;
        double ratePerKg;

        switch (serviceType.trim().toUpperCase()) {

            case "STANDARD":
                baseCharge = 4.00;
                ratePerKg = 1.20;
                break;

            case "EXPRESS":
                baseCharge = 7.00;
                ratePerKg = 2.00;
                break;

            case "PRIORITY":
                baseCharge = 10.00;
                ratePerKg = 3.00;
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported delivery service: " + serviceType);
        }

        double totalCost =
                baseCharge + (chargeableWeight * ratePerKg);

        if (!Double.isFinite(totalCost)) {

            throw new IllegalArgumentException(
                    "Calculated shipping cost is outside the supported range.");
        }

        return Math.round(totalCost * 100.0) / 100.0;
    }

    // Method 4: Compare all available shipping services
    public List<ShippingOption> compareShippingServices(
            double actualWeight,
            double length,
            double width,
            double height) {

        // Calculate chargeable weight once
        double chargeableWeight =
                calculateChargeableWeight(
                        actualWeight,
                        length,
                        width,
                        height
                );

        // Create a collection of available shipping options
        List<ShippingOption> options = new ArrayList<>();

        options.add(new ShippingOption(
                "STANDARD",
                calculateShippingCost(chargeableWeight, "STANDARD"),
                3,
                5
        ));

        options.add(new ShippingOption(
                "EXPRESS",
                calculateShippingCost(chargeableWeight, "EXPRESS"),
                1,
                2
        ));

        options.add(new ShippingOption(
                "PRIORITY",
                calculateShippingCost(chargeableWeight, "PRIORITY"),
                1,
                1
        ));

        // Sort options from cheapest to most expensive
        options.sort(
                Comparator.comparingDouble(
                        ShippingOption::shippingCost
                )
        );

        return List.copyOf(options);
    }

    // Method 5: Calculate destination-adjusted shipping cost
    public double calculateZoneAdjustedCost(
            double chargeableWeight,
            String serviceType,
            DeliveryZone destination) {

        // Reject an unspecified destination
        if (destination == null) {
            throw new IllegalArgumentException(
                    "Delivery destination must be provided.");
        }

        // Reuse the existing shipping calculation
        double shippingCost = calculateShippingCost(
                chargeableWeight,
                serviceType
        );

        // Add the destination-specific surcharge
        double totalCost =
                shippingCost + destination.getSurcharge();

        // Reject costs outside the supported range
        if (!Double.isFinite(totalCost)) {
            throw new IllegalArgumentException(
                    "Calculated shipping cost is outside the supported range.");
        }

        // Round the final price to two decimal places
        return Math.round(totalCost * 100.0) / 100.0;
    }


    // Method 6: Compare shipping services for a destination
    public List<ShippingOption> compareShippingServices(
            double actualWeight,
            double length,
            double width,
            double height,
            DeliveryZone destination) {

        // Reject an unspecified destination
        if (destination == null) {
            throw new IllegalArgumentException(
                    "Delivery destination must be provided.");
        }

        // Reuse the existing comparison calculations
        List<ShippingOption> baseOptions =
                compareShippingServices(
                        actualWeight,
                        length,
                        width,
                        height
                );

        List<ShippingOption> adjustedOptions =
                new ArrayList<>();

        // Apply destination rules to every delivery option
        for (ShippingOption option : baseOptions) {

            double adjustedCost =
                    calculateZoneAdjustedCost(
                            calculateChargeableWeight(
                                    actualWeight,
                                    length,
                                    width,
                                    height
                            ),
                            option.service(),
                            destination
                    );

            int adjustedMinimumDays =
                    option.minimumDeliveryDays()
                            + destination.getAdditionalDeliveryDays();

            int adjustedMaximumDays =
                    option.maximumDeliveryDays()
                            + destination.getAdditionalDeliveryDays();

            adjustedOptions.add(new ShippingOption(
                    option.service(),
                    adjustedCost,
                    adjustedMinimumDays,
                    adjustedMaximumDays
            ));
        }

        // Sort adjusted results by shipping cost
        adjustedOptions.sort(
                Comparator.comparingDouble(
                        ShippingOption::shippingCost
                )
        );

        return List.copyOf(adjustedOptions);
    }

}
