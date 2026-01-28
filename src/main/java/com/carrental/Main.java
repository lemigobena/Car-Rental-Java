/*
 * File: Main.java
 * Purpose: Entry point of the Car Rental System application.
 * Implementation: Extends JavaFX Application class. Sets up the primary stage, loads the initial LoginView,
 *                 and applies the global stylesheet.
 */
package com.carrental;

import com.carrental.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Car Rental System");

        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 800, 600);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void setScene(Scene scene) {
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
