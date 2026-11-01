package com.smartfood.domain;

/**
 * Represents a menu item offered by a restaurant.
 */
public class MenuItem implements java.io.Serializable {

    /** Keeps compatibility with menu items serialized by the earlier Sprint builds. */
    private static final long serialVersionUID = -4522679743021859488L;

    private final int id;
    private final String name;
    private double price;
    private boolean available;

    /**
     * Creates a new menu item.
     *
     * @param id unique menu item identifier
     * @param name menu item name
     * @param price menu item price
     * @param available whether the item is currently available
     */
    public MenuItem(int id, String name, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    /** Updates the item price after validating it is non-negative. */
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Price must be a non-negative number.");
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return name + " - " + String.format("%.2f", price) + " ILS";
    }
}
