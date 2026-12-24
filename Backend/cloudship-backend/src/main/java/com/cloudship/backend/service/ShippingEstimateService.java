
package com.cloudship.backend.service;

import com.cloudship.backend.model.DeliveryEstimate;
import com.cloudship.backend.model.DeliveryZone;
import com.cloudship.backend.model.ShippingOption;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShippingEstimateService {

    private final ShippingService shippingService;
    private final DeliveryDateService deliveryDateService;

    // Constructor-based dependency injection
    public ShippingEstimateService(
            ShippingService shippingService,
            DeliveryDateService deliveryDateService) {

        this.shippingService = shippingService;
        this.deliveryDateService = deliveryDateService;
    }

    // Compare delivery options and estimate arrival dates
    public List<DeliveryEstimate> estimateShippingDates(
            double actualWeight,
            double length,
            double width,
            double height,
            DeliveryZone destination,
            LocalDate dispatchDate) {

        if (dispatchDate == null) {
            throw new IllegalArgumentException(
                    "Dispatch date must be provided.");
        }

        // Reuse our tested destination-aware comparison
        List<ShippingOption> options =
                shippingService.compareShippingServices(
                        actualWeight,
                        length,
                        width,
                        height,
                        destination
                );

        List<DeliveryEstimate> estimates =
                new ArrayList<>();

        for (ShippingOption option : options) {

            LocalDate earliestDate =
                    deliveryDateService.calculateDeliveryDate(
                            dispatchDate,
                            option.minimumDeliveryDays()
                    );

            LocalDate latestDate =
                    deliveryDateService.calculateDeliveryDate(
                            dispatchDate,
                            option.maximumDeliveryDays()
                    );

            estimates.add(new DeliveryEstimate(
                    option.service(),
                    option.shippingCost(),
                    option.minimumDeliveryDays(),
                    option.maximumDeliveryDays(),
                    earliestDate,
                    latestDate
            ));
        }

        return List.copyOf(estimates);
    }
}
