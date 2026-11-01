
package com.smartfood.persistence;

import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Restaurant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void defaultConstructorSeedsRestaurants() {
        RestaurantRepository repository = new RestaurantRepository();

        List<Restaurant> restaurants = repository.findAll();

        assertEquals(3, restaurants.size());
        assertTrue(restaurants.stream()
            .anyMatch(r -> r.getId() == 1));
    }

    @Test
    void findAllReturnsSeparateList() {
        RestaurantRepository repository = new RestaurantRepository();

        List<Restaurant> restaurants = repository.findAll();
        restaurants.clear();

        assertEquals(3, repository.findAll().size());
    }

    @Test
    void setOpenUpdatesExistingRestaurant() {
        RestaurantRepository repository = new RestaurantRepository();

        assertTrue(repository.setOpen(1, false));
        assertFalse(repository.findAll().stream()
            .filter(r -> r.getId() == 1)
            .findFirst().orElseThrow().isOpen());
    }

    @Test
    void setOpenReturnsFalseForUnknownRestaurant() {
        RestaurantRepository repository = new RestaurantRepository();

        assertFalse(repository.setOpen(999, true));
    }

    @Test
    void updateMenuItemUpdatesAvailabilityAndPrice() {
        RestaurantRepository repository = new RestaurantRepository();

        assertTrue(repository.updateMenuItem(1, 1, false, 35.0));

        MenuItem item = repository.findAll().stream()
            .filter(r -> r.getId() == 1)
            .findFirst().orElseThrow()
            .getMenuItems().stream()
            .filter(m -> m.getId() == 1)
            .findFirst().orElseThrow();

        assertFalse(item.isAvailable());
        assertEquals(35.0, item.getPrice());
    }

    @Test
    void updateMenuItemRejectsInvalidPrices() {
        RestaurantRepository repository = new RestaurantRepository();

        assertFalse(repository.updateMenuItem(1, 1, true, -1));
        assertFalse(repository.updateMenuItem(1, 1, true, Double.NaN));
        assertFalse(repository.updateMenuItem(1, 1, true,
            Double.POSITIVE_INFINITY));
    }

    @Test
    void updateMenuItemReturnsFalseForUnknownIds() {
        RestaurantRepository repository = new RestaurantRepository();

        assertFalse(repository.updateMenuItem(999, 1, true, 10));
        assertFalse(repository.updateMenuItem(1, 999, true, 10));
    }

    @Test
    void pathConstructorSavesAndReloadsRestaurants() {
        Path file = tempDir.resolve("restaurants.dat");

        RestaurantRepository first = new RestaurantRepository(file);
        assertTrue(Files.exists(file));

        assertTrue(first.setOpen(1, false));

        RestaurantRepository second = new RestaurantRepository(file);

        Restaurant restaurant = second.findAll().stream()
            .filter(r -> r.getId() == 1)
            .findFirst().orElseThrow();

        assertFalse(restaurant.isOpen());
    }

    @Test
    void pathConstructorRejectsNullPath() {
        assertThrows(IllegalArgumentException.class,
            () -> new RestaurantRepository((Path) null));
    }

    @Test
    void pathConstructorRejectsInvalidFile() throws Exception {
        Path file = tempDir.resolve("invalid.dat");

        try (ObjectOutputStream out =
                 new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("invalid data");
        }

        assertThrows(IllegalStateException.class,
            () -> new RestaurantRepository(file));
    }
}
