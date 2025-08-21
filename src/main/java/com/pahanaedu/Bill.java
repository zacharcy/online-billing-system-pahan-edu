package com.pahanaedu;

/**
 * A simple POJO (Plain Old Java Object) to represent a Bill.
 * This class holds the data for a bill record from the database.
 */
public class Bill {

    private int id;
    private String accountNumber;
    private double totalAmount;
    private String generatedDate;

    // Default constructor
    public Bill() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(String generatedDate) {
        this.generatedDate = generatedDate;
    }
}