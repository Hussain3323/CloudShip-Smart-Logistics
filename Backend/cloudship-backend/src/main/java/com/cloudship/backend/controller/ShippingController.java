
package com.cloudship.backend.controller;

import com.cloudship.backend.model.DeliveryEstimate;
import com.cloudship.backend.model.DeliveryZone;
import com.cloudship.backend.model.ShippingOption;

import com.cloudship.backend.service.ShippingEstimateService;
import com.cloudship.backend.service.ShippingService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    // Business services injected through the constructor
    private final ShippingService shippingService;
    private final ShippingEstimateService shippingEstimateService;

    public ShippingController(
            ShippingService shippingService,
            ShippingEstimateService shippingEstimateService) {

        this.shippingService = shippingService;
        this.shippingEstimateService = shippingEstimateService;
    }

    // Endpoint 1: Calculate volumetric parcel weight
    @GetMapping("/volumetric-weight")
    public Map<String, Double> calculateVolumetricWeight(
            @RequestParam double length,
            @RequestParam double width,
            @RequestParam double height) {

        double volumetricWeight =
                shippingService.calculateVolumetricWeight(
                        length, width, height
                );

        return Map.of(
                "volumetricWeight", volumetricWeight
        );
    }

    // Endpoint 2: Calculate shipping quotation
    @GetMapping("/quote")
    public Map<String, Object> calculateShippingQuote(
            @RequestParam double weight,
            @RequestParam String service) {

        double shippingCost =
                shippingService.calculateShippingCost(
                        weight, service
                );

        return Map.of(
                "service", service.trim().toUpperCase(),
                "chargeableWeight", weight,
                "shippingCost", shippingCost
        );
    }

    // Endpoint 3: Calculate chargeable parcel weight
    @GetMapping("/chargeable-weight")
    public Map<String, Double> calculateChargeableWeight(
            @RequestParam double actualWeight,
            @RequestParam double length,
            @RequestParam double width,
            @RequestParam double height) {

        double chargeableWeight =
                shippingService.calculateChargeableWeight(
                        actualWeight, length, width, height
                );

        return Map.of(
                "chargeableWeight", chargeableWeight
        );
    }

    // Endpoint 4: Calculate a complete shipping quotation
    @GetMapping("/complete-quote")
    public Map<String, Object> calculateCompleteQuote(
            @RequestParam double actualWeight,
            @RequestParam double length,
            @RequestParam double width,
            @RequestParam double height,
            @RequestParam String service) {

        double volumetricWeight =
                shippingService.calculateVolumetricWeight(
                        length, width, height
                );

        double chargeableWeight =
                shippingService.calculateChargeableWeight(
                        actualWeight, length, width, height
                );

        double shippingCost =
                shippingService.calculateShippingCost(
                        chargeableWeight, service
                );

        return Map.of(
                "service", service.trim().toUpperCase(),
                "actualWeight", actualWeight,
                "volumetricWeight", volumetricWeight,
                "chargeableWeight", chargeableWeight,
                "shippingCost", shippingCost
        );
    }

    // Endpoint 5: Compare shipping services by destination
    @GetMapping("/compare")
    public List<ShippingOption> compareShippingServices(
            @RequestParam double actualWeight,
            @RequestParam double length,
            @RequestParam double width,
            @RequestParam double height,
            @RequestParam(defaultValue = "UK_MAINLAND")
            DeliveryZone destination) {

        return shippingService.compareShippingServices(
                actualWeight,
                length,
                width,
                height,
                destination
        );
    }

    // Endpoint 6: Compare services with estimated delivery dates
    @GetMapping("/estimate")
    public List<DeliveryEstimate> estimateShippingDates(
            @RequestParam double actualWeight,
            @RequestParam double length,
            @RequestParam double width,
            @RequestParam double height,
            @RequestParam(defaultValue = "UK_MAINLAND")
            DeliveryZone destination,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dispatchDate) {

        return shippingEstimateService.estimateShippingDates(
                actualWeight,
                length,
                width,
                height,
                destination,
                dispatchDate
        );
    }
}
