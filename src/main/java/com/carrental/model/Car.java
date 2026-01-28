/*
 * File: Car.java
 * Purpose: Represents a specific concrete type of vehicle: a Car.
 * Implementation: Extends the Vehicle abstract class. Adds 'type' (e.g., Sedan, SUV) and 'ownerId'
 *                 to link the car to a specific owner (e.g., an Admin).
 */
package com.carrental.model;

public class Car extends Vehicle {
    private String type; // e.g., Sedan, SUV
    private String ownerId;

    public Car(String id, String make, String model, double pricePerDay, String type, String ownerId) {
        super(id, make, model, pricePerDay);
        this.type = type;
        this.ownerId = ownerId;
    }

    public String getType() {
        return type;
    }

    public String getOwnerId() {
        return ownerId;
    }
}
