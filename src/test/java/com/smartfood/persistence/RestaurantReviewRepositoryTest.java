package com.smartfood.persistence;

import com.smartfood.domain.RestaurantReview;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RestaurantReviewRepositoryTest {
    @TempDir Path temp;
    @Test void savesReviewsAndComputesAverage() {
        RestaurantReviewRepository repo = new RestaurantReviewRepository(temp.resolve("reviews.tsv"));
        repo.save(new RestaurantReview(1, 10, "Pizza House", "customer", 5, "ممتاز", LocalDateTime.now()));
        repo.save(new RestaurantReview(2, 10, "Pizza House", "customer2", 3, "جيد", LocalDateTime.now()));
        assertEquals(2, repo.countForRestaurant(10));
        assertEquals(4.0, repo.averageRating(10), 0.001);
    }
    @Test void rejectsDuplicateReviewForSameOrder() {
        RestaurantReviewRepository repo = new RestaurantReviewRepository(temp.resolve("reviews.tsv"));
        repo.save(new RestaurantReview(1, 10, "Pizza House", "customer", 5, "ممتاز", LocalDateTime.now()));
        assertThrows(IllegalStateException.class, () -> repo.save(new RestaurantReview(1, 10, "Pizza House", "customer", 4, "تحديث", LocalDateTime.now())));
    }
}
