/*
 * File: CustomerDashboardView.java
 * Purpose: Provides the main user interface for Customers.
 * Implementation: JavaFX view using a TabPane layout.
 *                 Tabs include:
 *                 1. Rent a Car: Browse available cars, select dates (with validation), and submit requests.
 *                 2. My Rentals: View status of active/pending rentals.
 *                 3. Returned History: View past rentals.
 *                 4. Profile: Change password.
 */
package com.carrental.ui;

import com.carrental.Main;
import com.carrental.model.Car;
import com.carrental.model.Rental;
import com.carrental.model.User;
import com.carrental.service.CarService;
import com.carrental.service.RentalService;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class CustomerDashboardView {
    private final User customer;
    private final CarService carService = new CarService();
    private final RentalService rentalService = new RentalService();
    private final com.carrental.service.UserService userService = new com.carrental.service.UserService();

    public CustomerDashboardView(User customer) {
        this.customer = customer;
    }

    public Parent getView() {
        BorderPane layout = new BorderPane();
        String css = getClass().getResource("/styles.css").toExternalForm();
        layout.getStylesheets().add(css);

        // Header
        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(15));

        Label welcomeLabel = new Label("Welcome, " + customer.getUsername());
        welcomeLabel.getStyleClass().add("header-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().addAll("button", "logout-button");
        logoutButton.setOnAction(e -> {
            Scene scene = new Scene(new LoginView().getView(), 800, 600);
            scene.getStylesheets().add(css);
            Main.setScene(scene);
        });

        header.getChildren().addAll(welcomeLabel, spacer, logoutButton);
        layout.setTop(header);

        // Center Content
        TabPane tabPane = new TabPane();

        // Tab 1: Rent Car
        Tab rentTab = new Tab("Rent a Car");
        rentTab.setClosable(false);
        rentTab.setContent(createRentCarView());

        // Tab 2: My Rentals (Active)
        Tab activeTab = new Tab("My Rentals");
        activeTab.setClosable(false);
        activeTab.setContent(createMyRentalsView());

        // Tab 3: Returned History
        Tab returnedTab = new Tab("Returned / History");
        returnedTab.setClosable(false);
        returnedTab.setContent(createReturnedRentalsView());

        // Tab 4: Profile
        Tab profileTab = new Tab("Profile");
        profileTab.setClosable(false);
        profileTab.setContent(createProfileView());

        tabPane.getTabs().addAll(rentTab, activeTab, returnedTab, profileTab);
        layout.setCenter(tabPane);

        return layout;
    }

    private VBox createRentCarView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        ListView<Car> carListView = new ListView<>();
        carListView.setCellFactory(param -> new ListCell<>() {
            private final VBox card = new VBox(5);
            private final Label title = new Label();
            private final Label type = new Label();
            private final Label price = new Label();

            {
                card.getStyleClass().add("car-card");
                title.getStyleClass().add("car-title");
                type.getStyleClass().add("car-info");
                price.getStyleClass().add("car-price");
                card.getChildren().addAll(title, type, price);
            }

            @Override
            protected void updateItem(Car car, boolean empty) {
                super.updateItem(car, empty);
                if (empty || car == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    title.setText(car.getMake() + " " + car.getModel());
                    type.setText("Type: " + car.getType());
                    price.setText("$" + car.getPricePerDay() + " / day");
                    setGraphic(card);
                }
            }
        });
        carListView.getItems()
                .addAll(carService.getAll().stream().filter(Car::isAvailable).collect(Collectors.toList()));
        VBox.setVgrow(carListView, Priority.ALWAYS);

        HBox controls = new HBox(15);
        controls.setPadding(new Insets(15));
        controls.setStyle(
                "-fx-background-color: white; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Start Date");
        startDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now())); // Disable past dates
            }
        });

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setPromptText("End Date");

        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                endDatePicker.setDayCellFactory(picker -> new DateCell() {
                    @Override
                    public void updateItem(LocalDate date, boolean empty) {
                        super.updateItem(date, empty);
                        setDisable(empty || date.isBefore(newVal)); // Disable dates before start date
                    }
                });
                // Reset end date if it becomes invalid
                if (endDatePicker.getValue() != null && endDatePicker.getValue().isBefore(newVal)) {
                    endDatePicker.setValue(null);
                }
            }
        });

        Button rentButton = new Button("Rent Selected Car");
        rentButton.getStyleClass().add("button");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-weight: bold;");

        rentButton.setOnAction(e -> {
            Car selectedCar = carListView.getSelectionModel().getSelectedItem();
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();

            if (selectedCar != null && start != null && end != null && !end.isBefore(start)) {
                // Calculate days (inclusive of start and end date for simplicity, or at least 1
                // day)
                long days = ChronoUnit.DAYS.between(start, end);
                if (days == 0)
                    days = 1; // Minimum 1 day rental if same day

                double totalCost = days * selectedCar.getPricePerDay();

                Rental rental = new Rental(UUID.randomUUID().toString(), customer.getId(), selectedCar.getId(), start,
                        end, totalCost);
                rentalService.add(rental);

                selectedCar.setAvailable(false);
                carService.update(selectedCar);

                statusLabel.setText("Rental successful! Total Cost: " + totalCost);
                statusLabel.setStyle("-fx-text-fill: #27ae60;");

                // Refresh Available Cars
                carListView.getItems()
                        .setAll(carService.getAll().stream().filter(Car::isAvailable).collect(Collectors.toList()));

                refreshMyRentals();
            } else {
                statusLabel.setText("Please select a valid car and date range (End date must be >= Start date).");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            }
        });

        controls.getChildren().addAll(startDatePicker, endDatePicker, rentButton);
        vbox.getChildren().addAll(new Label("Available Cars"), carListView, controls, statusLabel);
        return vbox;
    }

    private ListView<Rental> myRentalsListView;
    private ListView<Rental> returnedRentalsListView;

    private VBox createMyRentalsView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        myRentalsListView = new ListView<>();
        setupRentalListView(myRentalsListView);
        refreshRentals();
        VBox.setVgrow(myRentalsListView, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Active Rentals (Pending/Approved)"), myRentalsListView);
        return vbox;
    }

    private VBox createReturnedRentalsView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        returnedRentalsListView = new ListView<>();
        setupRentalListView(returnedRentalsListView);
        refreshRentals(); // FIX: Explicitly refresh to populate this list
        VBox.setVgrow(returnedRentalsListView, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Past Rentals (Returned/Rejected)"), returnedRentalsListView);
        return vbox;
    }

    private void setupRentalListView(ListView<Rental> listView) {
        listView.setCellFactory(param -> new ListCell<>() {
            private final VBox card = new VBox(5);
            private final Label mainInfo = new Label();
            private final Label subInfo = new Label();
            private final Label status = new Label();

            {
                card.getStyleClass().add("car-card");
                mainInfo.getStyleClass().add("car-title");
                subInfo.getStyleClass().add("car-info");
                status.setStyle("-fx-font-weight: bold;");
                card.getChildren().addAll(mainInfo, subInfo, status);
            }

            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Optional<Car> carOpt = carService.getById(rental.getVehicleId());
                    String carName = carOpt.map(c -> c.getMake() + " " + c.getModel()).orElse("Unknown Car");

                    mainInfo.setText(carName);
                    subInfo.setText(rental.getStartDate() + " to " + rental.getEndDate() + " | Total: $"
                            + rental.getTotalCost());
                    status.setText(rental.getStatus());

                    if ("APPROVED".equals(rental.getStatus()) || "RETURNED".equals(rental.getStatus())) {
                        status.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else if ("REJECTED".equals(rental.getStatus())) {
                        status.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else {
                        status.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    }

                    setGraphic(card);
                }
            }
        });
    }

    private void refreshRentals() {
        if (myRentalsListView != null) {
            myRentalsListView.getItems().clear();
            myRentalsListView.getItems().addAll(rentalService.getRentalsByCustomer(customer.getId()).stream()
                    .filter(r -> "PENDING".equals(r.getStatus()) || "APPROVED".equals(r.getStatus()))
                    .collect(Collectors.toList()));
        }

        if (returnedRentalsListView != null) {
            returnedRentalsListView.getItems().clear();
            returnedRentalsListView.getItems().addAll(rentalService.getRentalsByCustomer(customer.getId()).stream()
                    .filter(r -> "RETURNED".equals(r.getStatus()) || "REJECTED".equals(r.getStatus()))
                    .collect(Collectors.toList()));
        }
    }

    // Helper to refresh both from anywhere
    private void refreshMyRentals() {
        refreshRentals();
    }

    private VBox createProfileView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        Label header = new Label("My Profile");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");

        infoBox.getChildren().addAll(
                new Label("Username: " + customer.getUsername()),
                new Label("Role: " + customer.getRole()));

        if (customer instanceof com.carrental.model.Customer) {
            com.carrental.model.Customer c = (com.carrental.model.Customer) customer;
            infoBox.getChildren().add(0, new Label("Name: " + c.getName()));
            infoBox.getChildren().add(new Label("Contact: " + c.getContact()));
        }

        Label changePassHeader = new Label("Change Password");
        changePassHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");

        PasswordField oldPasswordField = new PasswordField();
        oldPasswordField.setPromptText("Current Password");
        oldPasswordField.setMaxWidth(300);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");
        newPasswordField.setMaxWidth(300);

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");
        confirmPasswordField.setMaxWidth(300);

        Button changeButton = new Button("Update Password");
        changeButton.getStyleClass().add("button");

        Label statusLabel = new Label();

        changeButton.setOnAction(e -> {
            String oldPass = oldPasswordField.getText();
            String newPass = newPasswordField.getText();
            String confirmPass = confirmPasswordField.getText();

            if (!customer.validatePassword(oldPass)) {
                statusLabel.setText("Incorrect Current Password");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (newPass.isEmpty()) {
                statusLabel.setText("New password cannot be empty");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                statusLabel.setText("New passwords do not match");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            customer.setPassword(newPass);
            userService.update(customer);
            statusLabel.setText("Password Updated Successfully");
            statusLabel.setStyle("-fx-text-fill: green;");
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        });

        vbox.getChildren().addAll(header, infoBox, changePassHeader, oldPasswordField, newPasswordField,
                confirmPasswordField, changeButton, statusLabel);
        return vbox;
    }
}
