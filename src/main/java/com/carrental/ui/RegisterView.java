/*
 * File: RegisterView.java
 * Purpose: Displays the registration screen for new potential Customers.
 * Implementation: JavaFX view with form fields for username, password, name, and contact info.
 *                 Validates input and creates a new Customer entity via UserService.
 */
package com.carrental.ui;

import com.carrental.Main;
import com.carrental.model.Customer;
import com.carrental.service.UserService;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.UUID;

public class RegisterView {
    private final UserService userService = new UserService();

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setMaxWidth(450);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Customer Registration");
        titleLabel.getStyleClass().add("title-label");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(350);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(350);

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        nameField.setMaxWidth(350);

        TextField contactField = new TextField();
        contactField.setPromptText("Contact Info");
        contactField.setMaxWidth(350);

        Button registerButton = new Button("Register");
        registerButton.setMaxWidth(350);
        registerButton.getStyleClass().add("button");

        Button backButton = new Button("Back to Login");
        backButton.setMaxWidth(350);
        backButton.getStyleClass().add("button");

        Label statusLabel = new Label();

        registerButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String name = nameField.getText();
            String contact = contactField.getText();

            if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
                statusLabel.setText("All fields are required!");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            Customer newCustomer = new Customer(UUID.randomUUID().toString(), username, password, name, contact);
            userService.add(newCustomer);
            statusLabel.setText("Registration successful! Please login.");
            statusLabel.setStyle("-fx-text-fill: #27ae60;");
        });

        backButton.setOnAction(e -> {
            Main.setScene(new Scene(new LoginView().getView(), 800, 600));
        });

        card.getChildren().addAll(titleLabel, usernameField, passwordField, nameField, contactField, registerButton,
                backButton, statusLabel);
        layout.getChildren().add(card);

        return layout;
    }
}
