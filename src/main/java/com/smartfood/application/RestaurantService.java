package com.smartfood.application;

import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Restaurant;
import com.smartfood.persistence.RestaurantRepository;

import java.util.List;

/**
 * Provides restaurant and menu-related business operations.
 */
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    /**
     * Creates a restaurant service.
     *
     * @param restaurantRepository repository used to access restaurant data
     */
    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    /**
     * Returns only restaurants that are currently open.
     *
     * @return list of open restaurants
     */
    /** Returns every restaurant for manager administration. */
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    /** Allows a manager-facing UI to change the restaurant availability flag. */
    public boolean setRestaurantOpen(int restaurantId, boolean open) {
        return restaurantRepository.setOpen(restaurantId, open);
    }

    /** Changes an item's availability and price for manager menu administration. */
    public boolean updateMenuItem(int restaurantId, int menuItemId, boolean available, double price) {
        return restaurantRepository.updateMenuItem(restaurantId, menuItemId, available, price);
    }

    public List<Restaurant> getAvailableRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .filter(Restaurant::isOpen)
                .toList();
    }

    /**
     * Returns only available menu items for a restaurant.
     *
     * @param restaurant restaurant whose menu is requested
     * @return list of available menu items
     */
    public List<MenuItem> getAvailableMenuItems(Restaurant restaurant) {
        if (restaurant == null) {
            return List.of();
        }
        return restaurant.getAvailableMenuItems();
    }
}
