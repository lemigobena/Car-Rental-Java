/*
 * File: AdminDashboardView.java
 * Purpose: Provides the main user interface for Administrators.
 * Implementation: JavaFX view using a TabPane layout.
 *                 Tabs include:
 *                 1. Manage Cars: Add/Remove cars, validation of input.
 *                 2. Manage Rentals: Approve/Reject rental requests.
 *                 3. Completed Rentals: View history of returned cars.
 *                 4. Customers: View list of customers who have rented from this admin.
 *                 5. Profile: Change password.
 */
package com.carrental.ui;

import com.carrental.Main;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.User;
import com.carrental.service.CarService;
import com.carrental.service.RentalService;
import com.carrental.service.UserService;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class AdminDashboardView {
    private final User admin;
    private final CarService carService = new CarService();
    private final RentalService rentalService = new RentalService();
    private final UserService userService = new UserService();

    public AdminDashboardView(User admin) {
        this.admin = admin;
    }

    public Parent getView() {
        BorderPane layout = new BorderPane();
        String css = getClass().getResource("/styles.css").toExternalForm();
        layout.getStylesheets().add(css);

        // Header
        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(15));

        Label welcomeLabel = new Label("Welcome, " + admin.getUsername() + " (" + admin.getRole() + ")");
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

        // Tab 1: Manage Cars
        Tab carTab = new Tab("Manage Cars");
        carTab.setClosable(false);
        carTab.setContent(createCarManagementView());

        // Tab 2: Manage Rentals (Approvals)
        Tab rentalTab = new Tab("Manage Rentals");
        rentalTab.setClosable(false);
        rentalTab.setContent(createRentalManagementView());

        // Tab 3: Completed Rentals
        Tab completedTab = new Tab("Completed Rentals");
        completedTab.setClosable(false);
        completedTab.setContent(createCompletedRentalsView());

        // Tab 4: Customers (New)
        Tab customerTab = new Tab("Customers");
        customerTab.setClosable(false);
        customerTab.setContent(createCustomerListView());

        // Tab 4: Change Password
        Tab profileTab = new Tab("Profile");
        profileTab.setClosable(false);
        profileTab.setContent(createProfileView());

        tabPane.getTabs().addAll(carTab, rentalTab, completedTab, customerTab, profileTab);
        layout.setCenter(tabPane);

        return layout;
    }

    private VBox createCarManagementView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        // Add Car Form
        HBox form = new HBox(15);
        form.setPadding(new Insets(15));
        form.setStyle(
                "-fx-background-color: white; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        TextField makeField = new TextField();
        makeField.setPromptText("Make");
        TextField modelField = new TextField();
        modelField.setPromptText("Model");
        TextField priceField = new TextField();
        priceField.setPromptText("Price/Day");
        TextField typeField = new TextField();
        typeField.setPromptText("Type");
        Button addButton = new Button("Add Car");
        addButton.getStyleClass().add("button");

        ListView<Car> carListView = new ListView<>();
        carListView.setCellFactory(param -> new ListCell<>() {
            private final Button deleteButton = new Button("Delete");
            private final HBox root = new HBox(15);
            private final VBox card = new VBox(5);
            private final Label title = new Label();
            private final Label type = new Label();
            private final Label price = new Label();
            private final Region spacer = new Region();

            {
                deleteButton.getStyleClass().addAll("button");
                deleteButton.setStyle("-fx-background-color: #e74c3c;");

                card.getStyleClass().add("car-card"); // Actually the whole row could be the card, or just the info
                // To keep layout consistent with "Delete" button, let's make the root the
                // "card" visually or just style the VBox
                // Better: Apply card style to the VBox containing text, and put that in HBox
                // with button.

                // Let's style the custom VBox
                // Note: car-card has padding and background.

                title.getStyleClass().add("car-title");
                type.getStyleClass().add("car-info");
                price.getStyleClass().add("car-price");

                card.getChildren().addAll(title, type, price);
                HBox.setHgrow(spacer, Priority.ALWAYS);

                root.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                root.getStyleClass().add("car-card"); // Apply card style to the container
                root.getChildren().addAll(card, spacer, deleteButton);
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

                    boolean isOwner = car.getOwnerId() != null && car.getOwnerId().equals(admin.getId());
                    deleteButton.setVisible(isOwner);
                    deleteButton.setManaged(isOwner);

                    deleteButton.setOnAction(e -> {
                        carService.delete(car.getId());
                        refreshCarList(carListView);
                    });

                    setGraphic(root);
                }
            }
        });

        refreshCarList(carListView);
        VBox.setVgrow(carListView, Priority.ALWAYS);

        addButton.setOnAction(e -> {
            try {
                double price = Double.parseDouble(priceField.getText());
                Car car = new Car(UUID.randomUUID().toString(), makeField.getText(), modelField.getText(), price,
                        typeField.getText(), admin.getId());
                carService.add(car);
                refreshCarList(carListView);
                makeField.clear();
                modelField.clear();
                priceField.clear();
                typeField.clear();
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid Price");
                alert.show();
            }
        });

        form.getChildren().addAll(makeField, modelField, priceField, typeField, addButton);
        vbox.getChildren().addAll(new Label("Add New Car"), form, new Label("Existing Cars"), carListView);
        return vbox;
    }

    private void refreshCarList(ListView<Car> listView) {
        listView.getItems().clear();
        listView.getItems().addAll(carService.getAll().stream()
                .filter(c -> c.getOwnerId() != null && c.getOwnerId().equals(admin.getId()))
                .collect(Collectors.toList()));
    }

    private VBox createRentalManagementView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        ListView<Rental> rentalListView = new ListView<>();
        rentalListView.setCellFactory(param -> new ListCell<>() {
            private final Button approveButton = new Button("Approve");
            private final Button rejectButton = new Button("Reject");
            private final HBox pane = new HBox(10);
            private final VBox detailsBox = new VBox(5);
            private final Label rentalLabel = new Label();
            private final Label customerLabel = new Label();
            private final Region spacer = new Region();

            {
                approveButton.getStyleClass().add("button");
                approveButton.setStyle("-fx-background-color: #27ae60;");
                rejectButton.getStyleClass().add("button");
                rejectButton.setStyle("-fx-background-color: #e74c3c;");

                HBox.setHgrow(spacer, Priority.ALWAYS);
                detailsBox.getChildren().addAll(rentalLabel, customerLabel);
                pane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                pane.getChildren().addAll(detailsBox, spacer, approveButton, rejectButton);
            }

            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Optional<Car> car = carService.getById(rental.getVehicleId());
                    String carName = car.map(c -> c.getMake() + " " + c.getModel()).orElse("Unknown Car");

                    Optional<User> userOpt = userService.getById(rental.getCustomerId());
                    String customerInfo = "Unknown Customer";
                    if (userOpt.isPresent() && userOpt.get() instanceof Customer) {
                        Customer c = (Customer) userOpt.get();
                        customerInfo = "Customer: " + c.getName() + " | Contact: " + c.getContact();
                    }

                    rentalLabel.setText("Rental: " + carName + " (" + rental.getStartDate() + " to "
                            + rental.getEndDate() + ") - Total: " + rental.getTotalCost());
                    customerLabel.setText(customerInfo);
                    customerLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

                    boolean isPending = "PENDING".equals(rental.getStatus());
                    boolean isApproved = "APPROVED".equals(rental.getStatus());

                    approveButton.setVisible(isPending);
                    rejectButton.setVisible(isPending);
                    approveButton.setManaged(isPending);
                    rejectButton.setManaged(isPending);

                    Button completeButton = new Button("Complete Return");
                    completeButton.getStyleClass().add("button");
                    completeButton.setStyle("-fx-background-color: #3498db;"); // Blue
                    completeButton.setVisible(isApproved);
                    completeButton.setManaged(isApproved);

                    if (!isPending && !isApproved) {
                        rentalLabel.setText(rentalLabel.getText() + " [" + rental.getStatus() + "]");
                    }

                    approveButton.setOnAction(e -> {
                        rental.setStatus("APPROVED");
                        rentalService.update(rental);
                        refreshRentalList(rentalListView);
                    });

                    rejectButton.setOnAction(e -> {
                        rental.setStatus("REJECTED");
                        rentalService.update(rental);
                        car.ifPresent(c -> {
                            c.setAvailable(true);
                            carService.update(c);
                        });
                        refreshRentalList(rentalListView);
                    });

                    completeButton.setOnAction(e -> {
                        rental.setStatus("RETURNED");
                        rentalService.update(rental);
                        car.ifPresent(c -> {
                            c.setAvailable(true);
                            carService.update(c);
                        });
                        refreshRentalList(rentalListView);
                    });

                    pane.getChildren().clear();
                    pane.getChildren().addAll(detailsBox, spacer, approveButton, rejectButton, completeButton);
                    setGraphic(pane);
                }
            }
        });

        refreshRentalList(rentalListView);
        VBox.setVgrow(rentalListView, Priority.ALWAYS);

        vbox.getChildren().addAll(new Label("Manage Rentals (Pending Requests)"), rentalListView);
        return vbox;
    }

    private void refreshRentalList(ListView<Rental> listView) {
        listView.getItems().clear();
        // Filter rentals: Only show pending rentals for cars owned by this admin
        List<Rental> pending = rentalService.getAll().stream()
                .filter(r -> {
                    Optional<Car> car = carService.getById(r.getVehicleId());
                    return car.isPresent() && car.get().getOwnerId() != null
                            && car.get().getOwnerId().equals(admin.getId());
                })
                .filter(r -> "PENDING".equals(r.getStatus()) || "APPROVED".equals(r.getStatus())) // Show pending and
                                                                                                  // approved
                .collect(Collectors.toList());
        listView.getItems().addAll(pending);
    }

    private VBox createCompletedRentalsView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        Label instruction = new Label("History of Completed (Returned) Rentals");

        ListView<Rental> completedListView = new ListView<>();
        // Reuse similar cell factory but read-only
        completedListView.setCellFactory(param -> new ListCell<>() {
            private final HBox pane = new HBox(10);
            private final VBox detailsBox = new VBox(5);
            private final Label rentalLabel = new Label();
            private final Label customerLabel = new Label();
            private final Label statusLabel = new Label();
            private final Region spacer = new Region();

            {
                HBox.setHgrow(spacer, Priority.ALWAYS);
                detailsBox.getChildren().addAll(rentalLabel, customerLabel);
                pane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                pane.getChildren().addAll(detailsBox, spacer, statusLabel);
            }

            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Optional<Car> car = carService.getById(rental.getVehicleId());
                    String carName = car.map(c -> c.getMake() + " " + c.getModel()).orElse("Unknown Car");

                    Optional<User> userOpt = userService.getById(rental.getCustomerId());
                    String customerInfo = "Unknown Customer";
                    if (userOpt.isPresent() && userOpt.get() instanceof Customer) {
                        Customer c = (Customer) userOpt.get();
                        customerInfo = "Customer: " + c.getName() + " | Contact: " + c.getContact();
                    }

                    rentalLabel.setText("Rental: " + carName + " (" + rental.getStartDate() + " to "
                            + rental.getEndDate() + ") - Total: " + rental.getTotalCost());
                    customerLabel.setText(customerInfo);
                    customerLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
                    statusLabel.setText(rental.getStatus());

                    setGraphic(pane);
                }
            }
        });

        refreshCompletedRentals(completedListView);
        VBox.setVgrow(completedListView, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("button");
        refreshBtn.setOnAction(e -> refreshCompletedRentals(completedListView));

        vbox.getChildren().addAll(instruction, refreshBtn, completedListView);
        return vbox;
    }

    private void refreshCompletedRentals(ListView<Rental> listView) {
        listView.getItems().clear();
        List<Rental> completed = rentalService.getAll().stream()
                .filter(r -> {
                    Optional<Car> car = carService.getById(r.getVehicleId());
                    return car.isPresent() && car.get().getOwnerId() != null
                            && car.get().getOwnerId().equals(admin.getId());
                })
                .filter(r -> "RETURNED".equals(r.getStatus()))
                .collect(Collectors.toList());
        listView.getItems().addAll(completed);
    }

    // NEW: Customer List View
    private VBox createCustomerListView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        Label instruction = new Label("Customers who have rented your cars (Approved/Returned):");

        ListView<Customer> customerListView = new ListView<>();
        customerListView.setCellFactory(param -> new ListCell<>() {
            private final HBox pane = new HBox(10);
            private final VBox infoBox = new VBox(5);
            private final Label nameLabel = new Label();
            private final Label contactLabel = new Label();
            private final Label statsLabel = new Label();
            private final Region spacer = new Region();

            {
                pane.getStyleClass().add("car-card");
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                contactLabel.setStyle("-fx-text-fill: #555;");
                statsLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

                infoBox.getChildren().addAll(nameLabel, contactLabel, statsLabel);
                HBox.setHgrow(spacer, Priority.ALWAYS);
                pane.getChildren().addAll(infoBox, spacer);
            }

            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                if (empty || customer == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    List<Rental> allRentals = rentalService.getAll();
                    long myRentalsCount = allRentals.stream()
                            .filter(r -> {
                                Optional<Car> car = carService.getById(r.getVehicleId());
                                return r.getCustomerId().equals(customer.getId()) &&
                                        car.isPresent() &&
                                        car.get().getOwnerId() != null &&
                                        car.get().getOwnerId().equals(admin.getId());
                            })
                            .filter(r -> "APPROVED".equals(r.getStatus()) || "RETURNED".equals(r.getStatus()))
                            .count();

                    nameLabel.setText(customer.getName() + " (@" + customer.getUsername() + ")");
                    contactLabel.setText("Contact: " + customer.getContact());
                    statsLabel.setText("Total Rentals from You: " + myRentalsCount);
                    setGraphic(pane);
                }
            }
        });

        refreshCustomerList(customerListView);
        VBox.setVgrow(customerListView, Priority.ALWAYS);

        // Add a Refresh button
        Button refreshBtn = new Button("Refresh List");
        refreshBtn.getStyleClass().add("button");
        refreshBtn.setOnAction(e -> refreshCustomerList(customerListView));

        vbox.getChildren().addAll(instruction, refreshBtn, customerListView);
        return vbox;
    }

    private void refreshCustomerList(ListView<Customer> listView) {
        listView.getItems().clear();

        List<Rental> myCarRentals = rentalService.getAll().stream()
                .filter(r -> {
                    Optional<Car> car = carService.getById(r.getVehicleId());
                    return car.isPresent() && car.get().getOwnerId() != null
                            && car.get().getOwnerId().equals(admin.getId());
                })
                .filter(r -> "APPROVED".equals(r.getStatus()) || "RETURNED".equals(r.getStatus()))
                .collect(Collectors.toList());

        List<String> customerIds = myCarRentals.stream()
                .map(Rental::getCustomerId)
                .distinct()
                .collect(Collectors.toList());

        for (String custId : customerIds) {
            Optional<User> uOpt = userService.getById(custId);
            if (uOpt.isPresent() && uOpt.get() instanceof Customer) {
                listView.getItems().add((Customer) uOpt.get());
            }
        }
    }

    private VBox createProfileView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        Label header = new Label("My Profile");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 5;");
        infoBox.getChildren().addAll(
                new Label("Username: " + admin.getUsername()),
                new Label("Role: " + admin.getRole()));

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

            if (!admin.validatePassword(oldPass)) {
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

            admin.setPassword(newPass);
            userService.update(admin);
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
