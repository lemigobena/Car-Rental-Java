/*
 * File: Rental.java
 * Purpose: Represents a single rental transaction.
 * Implementation: Implements Serializable for persistence. stored details include customer ID, vehicle ID,
 *                 rental period (start/end dates), total cost, and current status (e.g., PENDING, RETURNED).
 */
package com.carrental.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Rental implements Serializable {
    private String id;
    private String customerId;
    private String vehicleId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalCost;

    private String status;

    public Rental(String id, String customerId, String vehicleId, LocalDate startDate, LocalDate endDate,
            double totalCost) {
        this.id = id;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalCost = totalCost;
        this.status = "PENDING";
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public String getStatus() {
        return status != null ? status : "PENDING";
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
