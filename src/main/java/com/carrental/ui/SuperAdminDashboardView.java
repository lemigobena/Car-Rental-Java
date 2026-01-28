/*
 * File: SuperAdminDashboardView.java
 * Purpose: Provides the main user interface for the Super Administrator.
 * Implementation: JavaFX view allowing the Super Admin to create and manage (delete) other Administrators.
 *                 Includes org type selection (Company/Individual) for new Admins.
 */
package com.carrental.ui;

import com.carrental.Main;
import com.carrental.model.Admin;
import com.carrental.model.User;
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

import java.util.UUID;
import java.util.stream.Collectors;

public class SuperAdminDashboardView {
    private final User superAdmin;
    private final UserService userService = new UserService();

    public SuperAdminDashboardView(User superAdmin) {
        this.superAdmin = superAdmin;
    }

    public Parent getView() {
        BorderPane layout = new BorderPane();
        String css = getClass().getResource("/styles.css").toExternalForm();
        layout.getStylesheets().add(css);

        // Header
        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(15));

        Label welcomeLabel = new Label("Super Admin Dashboard (" + superAdmin.getUsername() + ")");
        welcomeLabel.getStyleClass().add("header-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().addAll("button", "logout-button");
        logoutButton.setOnAction(e -> {
            Main.setScene(new Scene(new LoginView().getView(), 800, 600));
        });

        header.getChildren().addAll(welcomeLabel, spacer, logoutButton);
        layout.setTop(header);

        // Center: Admin Management
        layout.setCenter(createAdminManagementView());

        return layout;
    }

    private void refreshAdminList(ListView<User> listView) {
        listView.getItems().clear();
        listView.getItems().addAll(userService.getAll().stream()
                .filter(u -> u instanceof Admin && !u.getRole().equals("SUPER_ADMIN"))
                .collect(Collectors.toList()));
    }

    private VBox createAdminManagementView() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));

        // Create Admin Form
        HBox form = new HBox(15);
        form.setPadding(new Insets(15));
        form.setStyle(
                "-fx-background-color: white; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        ComboBox<String> orgTypeBox = new ComboBox<>();
        orgTypeBox.getItems().addAll("Company", "Individual");
        orgTypeBox.setPromptText("Org Type");
        orgTypeBox.setValue("Company"); // Default

        Button addButton = new Button("Create Admin");
        addButton.getStyleClass().add("button");

        ListView<User> adminListView = new ListView<>();
        adminListView.setCellFactory(param -> new ListCell<>() {
            private final Button deleteButton = new Button("Delete");
            private final HBox pane = new HBox(10);
            private final Label label = new Label();
            private final Region spacer = new Region();

            {
                deleteButton.getStyleClass().addAll("button");
                deleteButton.setStyle("-fx-background-color: #e74c3c;"); // Red
                HBox.setHgrow(spacer, Priority.ALWAYS);
                pane.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                pane.getChildren().addAll(label, spacer, deleteButton);
            }

            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    String orgInfo = "";
                    if (user instanceof Admin) {
                        orgInfo = " (" + ((Admin) user).getOrganizationType() + ")";
                    }
                    label.setText("Admin: " + user.getUsername() + orgInfo);

                    deleteButton.setOnAction(e -> {
                        userService.delete(user.getId());
                        refreshAdminList(adminListView);
                    });

                    setGraphic(pane);
                }
            }
        });

        refreshAdminList(adminListView);
        VBox.setVgrow(adminListView, Priority.ALWAYS);

        Label statusLabel = new Label();

        addButton.setOnAction(e -> {
            String u = usernameField.getText();
            String p = passwordField.getText();
            String org = orgTypeBox.getValue();

            if (u.isEmpty() || p.isEmpty()) {
                statusLabel.setText("Username and Password required");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            Admin newAdmin = new Admin(UUID.randomUUID().toString(), u, p, "ADMIN", org);
            userService.add(newAdmin);
            refreshAdminList(adminListView);
            usernameField.clear();
            passwordField.clear();
            statusLabel.setText("Admin Created");
            statusLabel.setStyle("-fx-text-fill: green;");
        });

        form.getChildren().addAll(usernameField, passwordField, orgTypeBox, addButton);
        vbox.getChildren().addAll(new Label("Create New Admin"), form, statusLabel, new Label("Existing Admins"),
                adminListView);
        return vbox;
    }
}
