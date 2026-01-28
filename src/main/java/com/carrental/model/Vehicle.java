/*
 * File: Vehicle.java
 * Purpose: Abstract base class representing a generic vehicle.
 * Implementation: Implements Serializable. Defines common attributes like id, make, model, price per day,
 *                 and availability status.
 */
package com.carrental.model;

import java.io.Serializable;

public abstract class Vehicle implements Serializable {
    private String id;
    private String make;
    private String model;
    private double pricePerDay;
    private boolean isAvailable;

    public Vehicle(String id, String make, String model, double pricePerDay) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.pricePerDay = pricePerDay;
        this.isAvailable = true;
    }

    public String getId() {
        return id;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return make + " " + model;
    }
}
