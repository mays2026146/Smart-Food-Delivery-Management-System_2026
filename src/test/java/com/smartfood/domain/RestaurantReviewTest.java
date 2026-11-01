
package com.smartfood.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class RestaurantReviewTest {

    @Test
    void constructorStoresAllValues() {
        LocalDateTime time = LocalDateTime.of(2026, 10, 26, 12, 0);

        RestaurantReview review = new RestaurantReview(
                1, 2, "Test Restaurant", "saba", 5, "Great food", time);

        assertEquals(1, review.getOrderId());
        assertEquals(2, review.getRestaurantId());
        assertEquals("Test Restaurant", review.getRestaurantName());
        assertEquals("saba", review.getCustomerUsername());
        assertEquals(5, review.getRating());
        assertEquals("Great food", review.getComment());
        assertEquals(time, review.getCreatedAt());
    }

    @Test
    void constructorRejectsInvalidOrderId() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(0, 1, "R", "user", 5, "", null));
    }

    @Test
    void constructorRejectsInvalidRestaurantId() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(1, 0, "R", "user", 5, "", null));
    }

    @Test
    void constructorRejectsRatingBelowOne() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(1, 1, "R", "user", 0, "", null));
    }

    @Test
    void constructorRejectsRatingAboveFive() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(1, 1, "R", "user", 6, "", null));
    }

    @Test
    void constructorRejectsNullUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(1, 1, "R", null, 5, "", null));
    }

    @Test
    void constructorRejectsBlankUsername() {
        assertThrows(IllegalArgumentException.class, () ->
                new RestaurantReview(1, 1, "R", "   ", 5, "", null));
    }

    @Test
    void constructorNormalizesNullAndWhitespaceValues() {
        RestaurantReview review = new RestaurantReview(
                1, 1, null, "user", 4, "  Nice!  ", null);

        assertEquals("", review.getRestaurantName());
        assertEquals("Nice!", review.getComment());
        assertNotNull(review.getCreatedAt());
    }

    @Test
    void constructorConvertsNullCommentToEmptyString() {
        RestaurantReview review = new RestaurantReview(
                1, 1, "R", "user", 4, null, LocalDateTime.now());

        assertEquals("", review.getComment());
    }

    @Test
    void acceptsMinimumAndMaximumRatings() {
        assertEquals(1, new RestaurantReview(
                1, 1, "R", "user", 1, "", LocalDateTime.now()).getRating());

        assertEquals(5, new RestaurantReview(
                1, 1, "R", "user", 5, "", LocalDateTime.now()).getRating());
    }
}
