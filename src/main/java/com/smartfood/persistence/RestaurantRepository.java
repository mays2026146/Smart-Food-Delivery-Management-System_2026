package com.smartfood.persistence;

import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Restaurant;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Restaurant/menu repository. A Path constructor persists the catalogue to disk. */
public class RestaurantRepository {
    private final List<Restaurant> restaurants = new ArrayList<>();
    private final Path storageFile;

    /** In-memory seeded catalogue for unit tests and compatibility. */
    public RestaurantRepository() {
        storageFile = null;
        seedDefaults();
    }

    /** Loads the catalogue from a file, or seeds and saves the initial catalogue. */
    public RestaurantRepository(Path storageFile) {
        if (storageFile == null) throw new IllegalArgumentException("Storage file is required.");
        this.storageFile = storageFile;
        if (Files.exists(storageFile)) load();
        else { seedDefaults(); persist(); }
        if (restaurants.isEmpty()) { seedDefaults(); persist(); }
    }

    private void seedDefaults() {
        restaurants.clear();
        Restaurant pizzaHouse = new Restaurant(1, "Pizza House", true, "Nablus", 20.0);
        pizzaHouse.addMenuItem(new MenuItem(1, "Margherita Pizza", 25.0, true));
        pizzaHouse.addMenuItem(new MenuItem(2, "Pepperoni Pizza", 32.0, true));
        pizzaHouse.addMenuItem(new MenuItem(3, "Mushroom Pizza", 28.0, false));

        Restaurant burgerStation = new Restaurant(2, "Burger Station", true, "Nablus", 20.0);
        burgerStation.addMenuItem(new MenuItem(4, "Classic Burger", 22.0, true));
        burgerStation.addMenuItem(new MenuItem(5, "Cheese Burger", 26.0, true));

        Restaurant closedRestaurant = new Restaurant(3, "Late Night Kitchen", false, "Nablus", 20.0);
        closedRestaurant.addMenuItem(new MenuItem(6, "Chicken Meal", 30.0, true));
        restaurants.add(pizzaHouse); restaurants.add(burgerStation); restaurants.add(closedRestaurant);
    }

    public List<Restaurant> findAll() { return new ArrayList<>(restaurants); }

    /** Updates a restaurant's open/closed state and persists the change. */
    public boolean setOpen(int restaurantId, boolean open) {
        for (Restaurant restaurant : restaurants) {
            if (restaurant.getId() == restaurantId) {
                restaurant.setOpen(open);
                persist();
                return true;
            }
        }
        return false;
    }

    /** Updates menu item availability and price, then saves the catalogue. */
    public boolean updateMenuItem(int restaurantId, int menuItemId, boolean available, double price) {
        if (!Double.isFinite(price) || price < 0) return false;
        for (Restaurant restaurant : restaurants) {
            if (restaurant.getId() == restaurantId) {
                for (MenuItem menuItem : restaurant.getMenuItems()) {
                    if (menuItem.getId() == menuItemId) {
                        menuItem.setAvailable(available);
                        menuItem.setPrice(price);
                        persist();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void load() {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(storageFile))) {
            Object data = in.readObject();
            if (!(data instanceof List<?> list)) throw new IOException("Invalid restaurant file format.");
            for (Object item : list) {
                if (!(item instanceof Restaurant)) throw new IOException("Invalid restaurant record.");
                restaurants.add((Restaurant) item);
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("Could not load restaurants from " + storageFile.toAbsolutePath(), ex);
        }
    }

    private void persist() {
        if (storageFile == null) return;
        try {
            Path absolute = storageFile.toAbsolutePath();
            if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(absolute))) {
                out.writeObject(new ArrayList<>(restaurants));
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save restaurants to " + storageFile.toAbsolutePath(), ex);
        }
    }
}
