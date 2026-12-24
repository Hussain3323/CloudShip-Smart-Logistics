
package com.cloudship.backend.service;

import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
public class DeliveryDateService {

    // Calculate an estimated arrival date using working days
    public LocalDate calculateDeliveryDate(
            LocalDate dispatchDate,
            int workingDays) {

        // Validate input
        if (dispatchDate == null) {
            throw new IllegalArgumentException(
                    "Dispatch date must be provided.");
        }

        if (workingDays <= 0 || workingDays > 365) {
            throw new IllegalArgumentException(
                    "Working days must be between 1 and 365.");
        }

        LocalDate estimatedDate = dispatchDate;
        int countedDays = 0;

        // Move forward until the required working days are counted
        while (countedDays < workingDays) {

            estimatedDate = estimatedDate.plusDays(1);

            DayOfWeek day = estimatedDate.getDayOfWeek();

            // Exclude Saturday and Sunday
            if (day != DayOfWeek.SATURDAY
                    && day != DayOfWeek.SUNDAY) {

                countedDays++;
            }
        }

        return estimatedDate;
    }
}
