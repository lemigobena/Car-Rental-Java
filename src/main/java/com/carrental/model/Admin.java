/*
 * File: Admin.java
 * Purpose: Represents an Administrator user in the system.
 * Implementation: Extends the User base class. Adds an 'organizationType' field to distinguish between
 *                 different types of admin entities (e.g., Company vs. Individual).
 */
package com.carrental.model;

public class Admin extends User {
    private String organizationType; // "Company" or "Individual"

    public Admin(String id, String username, String password, String organizationType) {
        super(id, username, password, "ADMIN");
        this.organizationType = organizationType;
    }

    public Admin(String id, String username, String password, String role, String organizationType) {
        super(id, username, password, role);
        this.organizationType = organizationType;
    }

    // Constructor for Super Admin or legacy support
    public Admin(String id, String username, String password) {
        super(id, username, password, "ADMIN");
        this.organizationType = "Company"; // Default
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }
}
