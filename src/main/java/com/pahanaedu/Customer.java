package com.pahanaedu;

// This class represents a customer and serves as a data model.
public class Customer {

    // Member variables to store customer data.
    private String accountNumber;
    private String name;
    private String address;
    private String phone;
    private int unitsConsumed;

    // Default constructor (required for Spring to create the object).
    public Customer() {
    }

    // Parameterized constructor for creating a new Customer object easily.
    public Customer(String accountNumber, String name, String address, String phone, int unitsConsumed) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.unitsConsumed = unitsConsumed;
    }

    // Getter and Setter methods for all the fields.
    // These methods allow other classes (like MainController and PahanaService)
    // to access and modify the private member variables.

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(int unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }
}