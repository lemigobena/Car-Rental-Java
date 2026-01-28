/*
 * File: Customer.java
 * Purpose: Represents a Customer user in the system.
 * Implementation: Extends the User base class. Stores additional customer-specific information
 *                 such as 'name' and 'contact'.
 */
package com.carrental.model;

public class Customer extends User {
    private String name;
    private String contact;

    public Customer(String id, String username, String password, String name, String contact) {
        super(id, username, password, "CUSTOMER");
        this.name = name;
        this.contact = contact;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }
}
