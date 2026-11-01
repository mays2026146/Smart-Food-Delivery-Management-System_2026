
package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.User;
import com.smartfood.persistence.RestaurantReviewRepository;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantReviewUITest {

    @Test
    void classShouldBeFinalAndHavePrivateConstructor() throws Exception {
        assertTrue(Modifier.isFinal(RestaurantReviewUI.class.getModifiers()));

        Constructor<?> constructor =
                RestaurantReviewUI.class.getDeclaredConstructor();

        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    void writeReviewMethodShouldHaveExpectedSignature() throws Exception {
        Method method = RestaurantReviewUI.class.getDeclaredMethod(
                "writeReview",
                java.awt.Component.class,
                User.class,
                Order.class,
                RestaurantReviewRepository.class
        );

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertTrue(Modifier.isStatic(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void showReviewsMethodShouldHaveExpectedSignature() throws Exception {
        Method method = RestaurantReviewUI.class.getDeclaredMethod(
                "showReviews",
                java.awt.Component.class,
                Restaurant.class,
                RestaurantReviewRepository.class
        );

        assertTrue(Modifier.isPublic(method.getModifiers()));
        assertTrue(Modifier.isStatic(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void classCanBeLoadedInCurrentEnvironment() {
        assertNotNull(RestaurantReviewUI.class);
    }

    @Test
    void detectWhetherEnvironmentIsHeadless() {
        // This test documents the environment; it does not test review behavior.
        assertDoesNotThrow(GraphicsEnvironment::isHeadless);
    }
}
