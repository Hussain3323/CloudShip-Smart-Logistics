
package com.cloudship.api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;

public class ShippingApiClient {

    // Public Azure-hosted Spring Boot REST API
    private static final String BASE_URL =
            "https://cloudship-api-gh2026-g2fxgpa9f9enbbgv.denmarkeast-01.azurewebsites.net/api/shipping";

    private final HttpClient httpClient;

    public ShippingApiClient() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    // Feature 1: Retrieve a single shipping quotation
    public String getCompleteQuote(
            double actualWeight,
            double length,
            double width,
            double height,
            String service) throws IOException, InterruptedException {

        String encodedService = URLEncoder.encode(
                service, StandardCharsets.UTF_8
        );

        String url = BASE_URL + "/complete-quote"
                + "?actualWeight=" + actualWeight
                + "&length=" + length
                + "&width=" + width
                + "&height=" + height
                + "&service=" + encodedService;

        return sendGetRequest(url);
    }

    // Feature 1: Compare services using UK Mainland by default
    public String getShippingComparison(
            double actualWeight,
            double length,
            double width,
            double height) throws IOException, InterruptedException {

        return getShippingComparison(
                actualWeight,
                length,
                width,
                height,
                "UK_MAINLAND"
        );
    }

    // Feature 2: Compare services by destination
    public String getShippingComparison(
            double actualWeight,
            double length,
            double width,
            double height,
            String destination) throws IOException, InterruptedException {

        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery destination must be provided."
            );
        }

        String encodedDestination = URLEncoder.encode(
                destination, StandardCharsets.UTF_8
        );

        String url = BASE_URL + "/compare"
                + "?actualWeight=" + actualWeight
                + "&length=" + length
                + "&width=" + width
                + "&height=" + height
                + "&destination=" + encodedDestination;

        return sendGetRequest(url);
    }

    // Feature 3: Retrieve shipping options with estimated delivery dates
    public String getShippingEstimates(
            double actualWeight,
            double length,
            double width,
            double height,
            String destination,
            LocalDate dispatchDate)
            throws IOException, InterruptedException {

        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery destination must be provided."
            );
        }

        if (dispatchDate == null) {
            throw new IllegalArgumentException(
                    "Dispatch date must be provided."
            );
        }

        String encodedDestination = URLEncoder.encode(
                destination, StandardCharsets.UTF_8
        );

        String url = BASE_URL + "/estimate"
                + "?actualWeight=" + actualWeight
                + "&length=" + length
                + "&width=" + width
                + "&height=" + height
                + "&destination=" + encodedDestination
                + "&dispatchDate=" + dispatchDate;

        return sendGetRequest(url);
    }

    // Shared HTTP request handler
    private String sendGetRequest(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(45))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "API returned HTTP " + response.statusCode()
                            + ": " + response.body()
            );
        }

        return response.body();
    }
}
