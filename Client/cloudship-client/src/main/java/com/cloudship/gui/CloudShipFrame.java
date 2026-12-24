
package com.cloudship.gui;

import com.cloudship.api.ShippingApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class CloudShipFrame extends JFrame {

    // Available customer actions
    private enum RequestMode {
        SINGLE, COMPARE, ESTIMATE
    }

    // Parcel input fields
    private final JTextField weightField = new JTextField(12);
    private final JTextField lengthField = new JTextField(12);
    private final JTextField widthField = new JTextField(12);
    private final JTextField heightField = new JTextField(12);

    // Feature 3: Dispatch date
    private final JTextField dispatchDateField =
            new JTextField(LocalDate.now().toString(), 12);

    // Single quotation service selector
    private final JComboBox<String> serviceBox =
            new JComboBox<>(new String[]{
                    "STANDARD", "EXPRESS", "PRIORITY"
            });

    // Feature 2: Destination selector
    private final JComboBox<String> destinationBox =
            new JComboBox<>(new String[]{
                    "UK Mainland",
                    "Northern Ireland",
                    "Scottish Highlands",
                    "International Zone"
            });

    // Action buttons
    private final JButton quoteButton =
            new JButton("Calculate Single Quote");

    private final JButton compareButton =
            new JButton("Compare All Services");

    private final JButton estimateButton =
            new JButton("Estimate Delivery Dates");

    // Single quotation results
    private final JTextArea resultArea =
            new JTextArea(10, 45);

    // Feature 1 and 2: Comparison table
    private final DefaultTableModel comparisonModel =
            new DefaultTableModel(
                    new String[]{
                            "Service",
                            "Price",
                            "Delivery Estimate",
                            "Category"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable comparisonTable =
            new JTable(comparisonModel);

    // Feature 3: Estimated delivery dates table
    private final DefaultTableModel estimateModel =
            new DefaultTableModel(
                    new String[]{
                            "Service",
                            "Price",
                            "Earliest Arrival",
                            "Latest Arrival",
                            "Category"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable estimateTable =
            new JTable(estimateModel);

    // Result summary labels
    private final JLabel recommendationLabel =
            new JLabel("Enter parcel details to compare services.");

    private final JLabel estimateSummaryLabel =
            new JLabel("Enter a dispatch date to estimate delivery.");

    private final JLabel statusLabel =
            new JLabel("Ready to connect to CloudShip Azure API.");

    private final JTabbedPane resultTabs =
            new JTabbedPane();

    private final ObjectMapper mapper =
            new ObjectMapper();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.UK);

    public CloudShipFrame() {

        // Window configuration
        setTitle("CloudShip - Smart Logistics Platform");
        setSize(1050, 780);
        setMinimumSize(new Dimension(900, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel =
                new JPanel(new BorderLayout(15, 15));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // Application heading
        JLabel titleLabel = new JLabel(
                "CloudShip - Smart Logistics Platform",
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24)
        );

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Parcel form with seven rows
        JPanel formPanel =
                new JPanel(new GridLayout(7, 2, 12, 10));

        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Parcel Information"
                )
        );

        formPanel.add(new JLabel("Actual Weight (kg):"));
        formPanel.add(weightField);

        formPanel.add(new JLabel("Length (cm):"));
        formPanel.add(lengthField);

        formPanel.add(new JLabel("Width (cm):"));
        formPanel.add(widthField);

        formPanel.add(new JLabel("Height (cm):"));
        formPanel.add(heightField);

        formPanel.add(new JLabel("Delivery Service:"));
        formPanel.add(serviceBox);

        formPanel.add(new JLabel("Delivery Destination:"));
        formPanel.add(destinationBox);

        // New dispatch date field
        formPanel.add(new JLabel("Dispatch Date (YYYY-MM-DD):"));
        formPanel.add(dispatchDateField);

        // Three action buttons
        JPanel buttonPanel =
                new JPanel(new GridLayout(1, 3, 10, 0));

        buttonPanel.add(quoteButton);
        buttonPanel.add(compareButton);
        buttonPanel.add(estimateButton);

        JPanel inputPanel =
                new JPanel(new BorderLayout(10, 12));

        inputPanel.add(formPanel, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // Tab 1: Single quotation
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        resultArea.setFont(
                new Font("Monospaced", Font.PLAIN, 14)
        );

        resultArea.setText(
                "Enter parcel details and click "
                        + "'Calculate Single Quote'."
        );

        resultTabs.addTab(
                "Single Quotation",
                new JScrollPane(resultArea)
        );

        // Tab 2: Service comparison
        configureTable(comparisonTable);

        JPanel comparisonPanel =
                new JPanel(new BorderLayout(10, 10));

        comparisonPanel.add(
                new JScrollPane(comparisonTable),
                BorderLayout.CENTER
        );

        recommendationLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        comparisonPanel.add(
                recommendationLabel,
                BorderLayout.SOUTH
        );

        resultTabs.addTab(
                "Service Comparison",
                comparisonPanel
        );

        // Tab 3: Estimated delivery dates
        configureTable(estimateTable);

        JPanel estimatePanel =
                new JPanel(new BorderLayout(10, 10));

        estimatePanel.add(
                new JScrollPane(estimateTable),
                BorderLayout.CENTER
        );

        estimateSummaryLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        estimatePanel.add(
                estimateSummaryLabel,
                BorderLayout.SOUTH
        );

        resultTabs.addTab(
                "Delivery Dates",
                estimatePanel
        );

        // Results section
        JPanel outputPanel =
                new JPanel(new BorderLayout(10, 10));

        outputPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "CloudShip Results"
                )
        );

        outputPanel.add(resultTabs, BorderLayout.CENTER);
        outputPanel.add(statusLabel, BorderLayout.SOUTH);

        outputPanel.setPreferredSize(
                new Dimension(950, 310)
        );

        mainPanel.add(outputPanel, BorderLayout.SOUTH);

        // Button event handlers
        quoteButton.addActionListener(
                event -> requestQuotation(RequestMode.SINGLE)
        );

        compareButton.addActionListener(
                event -> requestQuotation(RequestMode.COMPARE)
        );

        estimateButton.addActionListener(
                event -> requestQuotation(RequestMode.ESTIMATE)
        );

        add(mainPanel);
    }

    // Configure consistent table appearance
    private void configureTable(JTable table) {

        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
    }

    // Validate user input and contact the Azure backend
    private void requestQuotation(RequestMode mode) {

        try {

            double actualWeight = Double.parseDouble(
                    weightField.getText().trim()
            );

            double length = Double.parseDouble(
                    lengthField.getText().trim()
            );

            double width = Double.parseDouble(
                    widthField.getText().trim()
            );

            double height = Double.parseDouble(
                    heightField.getText().trim()
            );

            // Validate parcel measurements
            if (!Double.isFinite(actualWeight)
                    || !Double.isFinite(length)
                    || !Double.isFinite(width)
                    || !Double.isFinite(height)
                    || actualWeight <= 0
                    || length <= 0
                    || width <= 0
                    || height <= 0) {

                showError(
                        "Please enter positive, finite parcel values."
                );
                return;
            }

            String service =
                    (String) serviceBox.getSelectedItem();

            String destination =
                    getSelectedDestinationCode();

            // Dispatch date is required for Feature 3 only
            LocalDate dispatchDate = null;

            if (mode == RequestMode.ESTIMATE) {

                dispatchDate = LocalDate.parse(
                        dispatchDateField.getText().trim()
                );
            }

            // Capture date for the background worker
            final LocalDate selectedDispatchDate = dispatchDate;

            setRequestInProgress(true);

            statusLabel.setText(
                    "Connecting to Azure CloudShip service..."
            );

            // Switch to the appropriate results tab
            switch (mode) {

                case SINGLE -> {
                    resultTabs.setSelectedIndex(0);
                    resultArea.setText(
                            "Retrieving shipping quotation..."
                    );
                }

                case COMPARE -> {
                    resultTabs.setSelectedIndex(1);
                    comparisonModel.setRowCount(0);
                    recommendationLabel.setText(
                            "Loading shipping options..."
                    );
                }

                case ESTIMATE -> {
                    resultTabs.setSelectedIndex(2);
                    estimateModel.setRowCount(0);
                    estimateSummaryLabel.setText(
                            "Calculating estimated delivery dates..."
                    );
                }
            }

            // HTTP calls must not block Swing's UI thread
            SwingWorker<String, Void> worker =
                    new SwingWorker<>() {

                        @Override
                        protected String doInBackground()
                                throws Exception {

                            ShippingApiClient apiClient =
                                    new ShippingApiClient();

                            return switch (mode) {

                                case SINGLE ->
                                        apiClient.getCompleteQuote(
                                                actualWeight,
                                                length,
                                                width,
                                                height,
                                                service
                                        );

                                case COMPARE ->
                                        apiClient.getShippingComparison(
                                                actualWeight,
                                                length,
                                                width,
                                                height,
                                                destination
                                        );

                                case ESTIMATE ->
                                        apiClient.getShippingEstimates(
                                                actualWeight,
                                                length,
                                                width,
                                                height,
                                                destination,
                                                selectedDispatchDate
                                        );
                            };
                        }

                        @Override
                        protected void done() {

                            try {

                                String response = get();

                                switch (mode) {

                                    case SINGLE ->
                                            displaySingleQuote(response);

                                    case COMPARE ->
                                            displayComparison(response);

                                    case ESTIMATE ->
                                            displayDeliveryEstimates(response);
                                }

                                statusLabel.setText(
                                        "Response received successfully from Azure."
                                );

                            } catch (Exception error) {

                                Throwable cause =
                                        error.getCause() != null
                                                ? error.getCause()
                                                : error;

                                showError(
                                        "Unable to retrieve quotation: "
                                                + cause.getMessage()
                                );

                            } finally {
                                setRequestInProgress(false);
                            }
                        }
                    };

            worker.execute();

        } catch (NumberFormatException error) {

            showError(
                    "Invalid input. Enter numbers for "
                            + "weight and dimensions."
            );

        } catch (DateTimeParseException error) {

            resultTabs.setSelectedIndex(2);

            showError(
                    "Invalid dispatch date. "
                            + "Use YYYY-MM-DD, for example 2026-12-14."
            );

        } catch (IllegalArgumentException error) {

            showError(error.getMessage());
        }
    }

    // Convert destination display name to backend enum
    private String getSelectedDestinationCode() {

        String destination =
                (String) destinationBox.getSelectedItem();

        if (destination == null) {
            throw new IllegalArgumentException(
                    "Please select a delivery destination."
            );
        }

        return switch (destination) {
            case "UK Mainland" -> "UK_MAINLAND";
            case "Northern Ireland" -> "NORTHERN_IRELAND";
            case "Scottish Highlands" -> "SCOTTISH_HIGHLANDS";
            case "International Zone" -> "INTERNATIONAL";
            default -> throw new IllegalArgumentException(
                    "Unsupported delivery destination."
            );
        };
    }

    // Feature 1: Display original single-service quotation
    private void displaySingleQuote(String response)
            throws Exception {

        JsonNode quotation = mapper.readTree(response);

        String deliveryService =
                quotation.path("service").asText();

        double actualWeight =
                quotation.path("actualWeight").asDouble();

        double volumetricWeight =
                quotation.path("volumetricWeight").asDouble();

        double chargeableWeight =
                quotation.path("chargeableWeight").asDouble();

        double shippingCost =
                quotation.path("shippingCost").asDouble();

        String formattedQuote = String.format(
                Locale.UK,
                "CLOUDSHIP SHIPPING QUOTATION%n%n"
                        + "Delivery Service: %s%n"
                        + "Actual Weight: %.2f kg%n"
                        + "Volumetric Weight: %.2f kg%n"
                        + "Chargeable Weight: %.2f kg%n"
                        + "--------------------------------%n"
                        + "ESTIMATED SHIPPING COST: £%.2f",
                deliveryService,
                actualWeight,
                volumetricWeight,
                chargeableWeight,
                shippingCost
        );

        resultArea.setText(formattedQuote);
        resultArea.setCaretPosition(0);
        resultTabs.setSelectedIndex(0);
    }

    // Feature 1 and 2: Destination-aware service comparison
    private void displayComparison(String response)
            throws Exception {

        JsonNode options = mapper.readTree(response);

        validateOptions(options);

        comparisonModel.setRowCount(0);

        String cheapestService = findCheapestService(options);
        String fastestService = findFastestService(options);

        double lowestPrice =
                options.get(0).path("shippingCost").asDouble();

        for (JsonNode option : options) {

            String service =
                    option.path("service").asText();

            double price =
                    option.path("shippingCost").asDouble();

            int minimumDays =
                    option.path("minimumDeliveryDays").asInt();

            int maximumDays =
                    option.path("maximumDeliveryDays").asInt();

            String deliveryWindow =
                    minimumDays == maximumDays
                            ? minimumDays + " working day(s)"
                            : minimumDays + "-"
                            + maximumDays
                            + " working days";

            comparisonModel.addRow(new Object[]{
                    service,
                    String.format(Locale.UK, "£%.2f", price),
                    deliveryWindow,
                    getCategory(
                            service,
                            cheapestService,
                            fastestService
                    )
            });
        }

        recommendationLabel.setText(
                String.format(
                        Locale.UK,
                        "Destination: %s  |  Cheapest: %s (£%.2f)"
                                + "  |  Fastest: %s",
                        destinationBox.getSelectedItem(),
                        cheapestService,
                        lowestPrice,
                        fastestService
                )
        );

        resultTabs.setSelectedIndex(1);
    }

    // Feature 3: Display earliest and latest delivery dates
    private void displayDeliveryEstimates(String response)
            throws Exception {

        JsonNode estimates = mapper.readTree(response);

        validateOptions(estimates);

        estimateModel.setRowCount(0);

        String cheapestService =
                findCheapestService(estimates);

        String fastestService =
                findFastestService(estimates);

        for (JsonNode estimate : estimates) {

            String service =
                    estimate.path("service").asText();

            double shippingCost =
                    estimate.path("shippingCost").asDouble();

            // Parse ISO date strings returned by Azure
            LocalDate earliestDate = LocalDate.parse(
                    estimate.path("earliestDeliveryDate").asText()
            );

            LocalDate latestDate = LocalDate.parse(
                    estimate.path("latestDeliveryDate").asText()
            );

            estimateModel.addRow(new Object[]{
                    service,
                    String.format(
                            Locale.UK,
                            "£%.2f",
                            shippingCost
                    ),
                    earliestDate.format(DATE_FORMAT),
                    latestDate.format(DATE_FORMAT),
                    getCategory(
                            service,
                            cheapestService,
                            fastestService
                    )
            });
        }

        estimateSummaryLabel.setText(
                "Destination: " + destinationBox.getSelectedItem()
                        + "  |  Dispatch: "
                        + dispatchDateField.getText().trim()
                        + "  |  Cheapest: " + cheapestService
                        + "  |  Fastest: " + fastestService
        );

        resultTabs.setSelectedIndex(2);
    }

    // Validate JSON arrays received from the backend
    private void validateOptions(JsonNode options) {

        if (!options.isArray() || options.isEmpty()) {
            throw new IllegalArgumentException(
                    "No shipping options were returned by Azure."
            );
        }
    }

    // Identify the lowest priced service
    private String findCheapestService(JsonNode options) {

        double lowestPrice = Double.POSITIVE_INFINITY;
        String cheapestService = "";

        for (JsonNode option : options) {

            double price =
                    option.path("shippingCost").asDouble();

            if (price < lowestPrice) {
                lowestPrice = price;
                cheapestService =
                        option.path("service").asText();
            }
        }

        return cheapestService;
    }

    // Identify the fastest delivery service
    private String findFastestService(JsonNode options) {

        int fastestDays = Integer.MAX_VALUE;
        String fastestService = "";

        for (JsonNode option : options) {

            int maximumDays =
                    option.path("maximumDeliveryDays").asInt();

            if (maximumDays < fastestDays) {
                fastestDays = maximumDays;
                fastestService =
                        option.path("service").asText();
            }
        }

        return fastestService;
    }

    // Create readable service classifications
    private String getCategory(
            String service,
            String cheapestService,
            String fastestService) {

        boolean cheapest = service.equals(cheapestService);
        boolean fastest = service.equals(fastestService);

        if (cheapest && fastest) {
            return "Cheapest / Fastest";
        }

        if (cheapest) {
            return "Cheapest";
        }

        if (fastest) {
            return "Fastest";
        }

        return "";
    }

    // Prevent duplicate requests while contacting Azure
    private void setRequestInProgress(boolean inProgress) {

        quoteButton.setEnabled(!inProgress);
        compareButton.setEnabled(!inProgress);
        estimateButton.setEnabled(!inProgress);

        destinationBox.setEnabled(!inProgress);
        serviceBox.setEnabled(!inProgress);

        weightField.setEnabled(!inProgress);
        lengthField.setEnabled(!inProgress);
        widthField.setEnabled(!inProgress);
        heightField.setEnabled(!inProgress);
        dispatchDateField.setEnabled(!inProgress);
    }

    // Display user-friendly validation and networking errors
    private void showError(String message) {

        statusLabel.setText("Error: " + message);

        int selectedTab = resultTabs.getSelectedIndex();

        if (selectedTab == 0) {
            resultArea.setText(message);

        } else if (selectedTab == 1) {
            comparisonModel.setRowCount(0);
            recommendationLabel.setText(message);

        } else {
            estimateModel.setRowCount(0);
            estimateSummaryLabel.setText(message);
        }
    }
}
