/*
 * File: LoginView.java
 * Purpose: Displays the authentication screen.
 * Implementation: JavaFX view with username/password fields.
 *                 Authenticates users via UserService and redirects them to the appropriate dashboard
 *                 (SuperAdmin, Admin, or Customer) based on their role.
 */
package com.carrental.ui;

import com.carrental.model.User;
import com.carrental.service.UserService;
import com.carrental.Main;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginView {
    private final UserService userService = new UserService();

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        // Card Container
        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Car Rental System");
        titleLabel.getStyleClass().add("title-label");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(300);
        loginButton.getStyleClass().add("button");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");

        Hyperlink registerLink = new Hyperlink("Register as Customer");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            User user = userService.authenticate(username, password);
            if (user != null) {
                if (user.getRole().equals("SUPER_ADMIN")) {
                    Main.setScene(new Scene(new SuperAdminDashboardView(user).getView(), 1000, 700));
                } else if (user.getRole().equals("ADMIN")) {
                    Main.setScene(new Scene(new AdminDashboardView(user).getView(), 1000, 700));
                } else {
                    Main.setScene(new Scene(new CustomerDashboardView(user).getView(), 1000, 700));
                }
            } else {
                errorLabel.setText("Invalid credentials!");
            }
        });

        registerLink.setOnAction(e -> {
            Main.setScene(new Scene(new RegisterView().getView(), 600, 500));
        });

        card.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, errorLabel, registerLink);
        layout.getChildren().add(card);

        return layout;
    }
}
