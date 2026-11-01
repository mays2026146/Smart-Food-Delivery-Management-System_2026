
package com.smartfood.application;

import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Restaurant;
import com.smartfood.persistence.RestaurantRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestaurantServiceTest {

    private RestaurantRepository repository;
    private RestaurantService service;

    @BeforeEach
    void setUp() {
        repository = mock(RestaurantRepository.class);
        service = new RestaurantService(repository);
    }

    @Test
    void getAllRestaurantsReturnsRepositoryResults() {
        List<Restaurant> restaurants = List.of(
                mock(Restaurant.class),
                mock(Restaurant.class)
        );

        when(repository.findAll()).thenReturn(restaurants);

        assertEquals(restaurants, service.getAllRestaurants());
        verify(repository).findAll();
    }

    @Test
    void setRestaurantOpenDelegatesToRepository() {
        when(repository.setOpen(1, true)).thenReturn(true);

        assertTrue(service.setRestaurantOpen(1, true));

        verify(repository).setOpen(1, true);
    }

    @Test
    void setRestaurantOpenReturnsFalseWhenUpdateFails() {
        when(repository.setOpen(99, false)).thenReturn(false);

        assertFalse(service.setRestaurantOpen(99, false));
    }

    @Test
    void updateMenuItemDelegatesToRepository() {
        when(repository.updateMenuItem(1, 10, true, 25.0))
                .thenReturn(true);

        assertTrue(service.updateMenuItem(1, 10, true, 25.0));

        verify(repository).updateMenuItem(1, 10, true, 25.0);
    }

    @Test
    void updateMenuItemReturnsFalseWhenUpdateFails() {
        when(repository.updateMenuItem(1, 10, false, 30.0))
                .thenReturn(false);

        assertFalse(service.updateMenuItem(1, 10, false, 30.0));
    }

    @Test
    void getAvailableRestaurantsReturnsOnlyOpenRestaurants() {
        Restaurant openRestaurant = mock(Restaurant.class);
        Restaurant closedRestaurant = mock(Restaurant.class);

        when(openRestaurant.isOpen()).thenReturn(true);
        when(closedRestaurant.isOpen()).thenReturn(false);

        when(repository.findAll())
                .thenReturn(List.of(openRestaurant, closedRestaurant));

        List<Restaurant> result = service.getAvailableRestaurants();

        assertEquals(1, result.size());
        assertSame(openRestaurant, result.get(0));
    }

    @Test
    void getAvailableRestaurantsReturnsEmptyListWhenNoneAreOpen() {
        Restaurant closedRestaurant = mock(Restaurant.class);

        when(closedRestaurant.isOpen()).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of(closedRestaurant));

        assertTrue(service.getAvailableRestaurants().isEmpty());
    }

    @Test
    void getAvailableMenuItemsReturnsEmptyListForNullRestaurant() {
        assertTrue(service.getAvailableMenuItems(null).isEmpty());
    }

    @Test
    void getAvailableMenuItemsReturnsRestaurantAvailableItems() {
        Restaurant restaurant = mock(Restaurant.class);
        MenuItem item = mock(MenuItem.class);

        when(restaurant.getAvailableMenuItems()).thenReturn(List.of(item));

        List<MenuItem> result = service.getAvailableMenuItems(restaurant);

        assertEquals(1, result.size());
        assertSame(item, result.get(0));
        verify(restaurant).getAvailableMenuItems();
    }

    @Test
    void getAvailableMenuItemsReturnsEmptyListWhenNoItemsAreAvailable() {
        Restaurant restaurant = mock(Restaurant.class);

        when(restaurant.getAvailableMenuItems()).thenReturn(List.of());

        assertTrue(service.getAvailableMenuItems(restaurant).isEmpty());
    }
}
