package com.smartfood.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a restaurant in the Smart Food Delivery System.
 */
public class Restaurant implements java.io.Serializable {

    private final int id;
    private final String name;
    private boolean open;
    private final List<MenuItem> menuItems;
    private final String deliveryZone;
    private final double minimumOrderValue;

    /**
     * Creates a new restaurant.
     *
     * @param id unique restaurant identifier
     * @param name restaurant name
     * @param open whether the restaurant is currently open
     */
    public Restaurant(int id, String name, boolean open) {
        this(id, name, open, "Nablus", 20.0);
    }

    /**
     * Creates a restaurant with delivery policies.
     *
     * @param id unique restaurant identifier
     * @param name restaurant name
     * @param open whether the restaurant is currently open
     * @param deliveryZone city/zone served by the restaurant
     * @param minimumOrderValue minimum order value accepted by the restaurant
     */
    public Restaurant(int id, String name, boolean open,
                      String deliveryZone, double minimumOrderValue) {
        this.id = id;
        this.name = name;
        this.open = open;
        this.menuItems = new ArrayList<>();
        this.deliveryZone = deliveryZone;
        this.minimumOrderValue = minimumOrderValue;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOpen() {
        return open;
    }

    public String getDeliveryZone() {
        return deliveryZone;
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public boolean serves(DeliveryAddress address) {
        return address != null && address.isValid()
                && deliveryZone.equalsIgnoreCase(address.getCity().trim());
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    /**
     * Adds a menu item to the restaurant.
     *
     * @param item menu item to add
     */
    public void addMenuItem(MenuItem item) {
        menuItems.add(item);
    }

    /**
     * Returns all menu items.
     *
     * @return unmodifiable list of menu items
     */
    public List<MenuItem> getMenuItems() {
        return Collections.unmodifiableList(menuItems);
    }

    /**
     * Returns only currently available menu items.
     *
     * @return list of available menu items
     */
    public List<MenuItem> getAvailableMenuItems() {
        return menuItems.stream()
                .filter(MenuItem::isAvailable)
                .toList();
    }

    @Override
    public String toString() {
        return name;
    }
}
