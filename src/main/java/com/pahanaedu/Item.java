package com.pahanaedu;

/**
 * A simple POJO (Plain Old Java Object) to represent an Item.
 * This class holds the data for an item record from the database.
 */
public class Item {

    private int id;
    private String name;
    private double price;

    // Default constructor
    public Item() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
