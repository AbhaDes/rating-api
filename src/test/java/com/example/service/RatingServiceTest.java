package com.example.service;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.List;
import com.example.ratingapi.repository.RatingRepository;
import com.example.ratingapi.service.RatingService;
import com.example.ratingapi.RatingapiApplication;
import com.example.ratingapi.model.FilterType;
import com.example.ratingapi.model.Rating;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;


@SpringBootTest(classes = RatingapiApplication.class)
@Transactional

public class RatingServiceTest {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private RatingService ratingService;

    //SORTING TESTING
    @Test
    //newest testing
    public void testGetRatingsWithPaginationAndNewestSort_MultipleRatings() {
        // Arrange: Insert ratings with varying timestamps
        String assetId = "asset123";

        Rating r1 = new Rating(3.0, "Oldest", "user1", assetId);
        r1.setTimestamp(LocalDateTime.now().minusDays(3));

        Rating r2 = new Rating(4.0, "Older", "user2", assetId);
        r2.setTimestamp(LocalDateTime.now().minusDays(2));

        Rating r3 = new Rating(4.5, "Newer", "user3", assetId);
        r3.setTimestamp(LocalDateTime.now().minusDays(1));

        Rating r4 = new Rating(5.0, "Newest", "user4", assetId);
        r4.setTimestamp(LocalDateTime.now());

        ratingRepository.saveAll(List.of(r1, r2, r3, r4));

        // Act: Get first page of size 3, sorted by NEWEST
        Page<Rating> result = ratingService.getRatingsWithPagination(assetId, 0, 3, FilterType.NEWEST);

        // Assert
        assertNotNull(result);
        List<Rating> pageContent = result.getContent();

        // Check that we only got 3 results (pagination)
        assertEquals(3, pageContent.size());

        // Check sorting order: newest to oldest
        assertTrue(pageContent.get(0).getTimestamp().isAfter(pageContent.get(1).getTimestamp()));
        assertTrue(pageContent.get(1).getTimestamp().isAfter(pageContent.get(2).getTimestamp()));

        // Optional: Check that the top rating is the one we inserted last
        assertEquals("Newest", pageContent.get(0).getReview());
    }
    //oldest testing 
    @Test
    public void testGetRatingsWithPaginationAndOldestSort_MultipleRatings() {
        String assetId = "asset123";

        Rating r1 = new Rating(3.0, "Oldest", "user1", assetId);
        r1.setTimestamp(LocalDateTime.now().minusDays(3));

        Rating r2 = new Rating(4.0, "Older", "user2", assetId);
        r2.setTimestamp(LocalDateTime.now().minusDays(2));

        Rating r3 = new Rating(4.5, "Newer", "user3", assetId);
        r3.setTimestamp(LocalDateTime.now().minusDays(1));

        Rating r4 = new Rating(5.0, "Newest", "user4", assetId);
        r4.setTimestamp(LocalDateTime.now());

        ratingRepository.saveAll(List.of(r1, r2, r3, r4));

        Page<Rating> result = ratingService.getRatingsWithPagination(assetId, 0, 3, FilterType.OLDEST);
        List<Rating> pageContent = result.getContent();

        assertEquals(3, pageContent.size());
        assertTrue(pageContent.get(0).getTimestamp().isBefore(pageContent.get(1).getTimestamp()));
        assertTrue(pageContent.get(1).getTimestamp().isBefore(pageContent.get(2).getTimestamp()));
        assertEquals("Oldest", pageContent.get(0).getReview());
    }

    //highest testing 
    @Test
    public void testGetRatingsWithPaginationAndHighestRatedSort() {
        String assetId = "asset123";

        Rating r1 = new Rating(3.0, "Low", "user1", assetId);
        Rating r2 = new Rating(4.0, "Medium", "user2", assetId);
        Rating r3 = new Rating(4.5, "High", "user3", assetId);
        Rating r4 = new Rating(5.0, "Highest", "user4", assetId);

        ratingRepository.saveAll(List.of(r1, r2, r3, r4));

        Page<Rating> result = ratingService.getRatingsWithPagination(assetId, 0, 3, FilterType.HIGHEST);
        List<Rating> pageContent = result.getContent();

        assertEquals(3, pageContent.size());
        assertTrue(pageContent.get(0).getStar() > pageContent.get(1).getStar());
        assertTrue(pageContent.get(1).getStar() > pageContent.get(2).getStar());
        assertEquals("Highest", pageContent.get(0).getReview());
    }
    //lowest rated test
    @Test
    public void testGetRatingsWithPaginationAndLowestRatedSort() {
        String assetId = "asset123";

        Rating r1 = new Rating(3.0, "Low", "user1", assetId);
        Rating r2 = new Rating(4.0, "Medium", "user2", assetId);
        Rating r3 = new Rating(4.5, "High", "user3", assetId);
        Rating r4 = new Rating(5.0, "Highest", "user4", assetId);

        ratingRepository.saveAll(List.of(r1, r2, r3, r4));

        Page<Rating> result = ratingService.getRatingsWithPagination(assetId, 0, 3, FilterType.LOWEST);
        List<Rating> pageContent = result.getContent();

        assertEquals(3, pageContent.size());
        assertTrue(pageContent.get(0).getStar() < pageContent.get(1).getStar());
        assertTrue(pageContent.get(1).getStar() < pageContent.get(2).getStar());
        assertEquals("Low", pageContent.get(0).getReview());
    }

    @Test
    void testGetRatingsWithPagination_InvalidFilter_ShouldThrowException() {
        // Arrange
        String assetId = "asset123";
        int page = 0;
        int size = 10;

        // Invalid filter (null simulates a case not handled in switch)
        FilterType invalidFilter = null;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.getRatingsWithPagination(assetId, page, size, invalidFilter);
        });
    }

    //AVERAGE TESTING
    @Test
    public void testUpdateAverageRating_ShouldReturnCorrectAverage() {
        String assetId = "asset123";

        Rating r1 = new Rating(4.0, "Solid", "user1", assetId);
        Rating r2 = new Rating(5.0, "Great", "user2", assetId);
        Rating r3 = new Rating(3.0, "Okay", "user3", assetId);

        ratingRepository.saveAll(List.of(r1, r2, r3));

        double average = ratingService.updateAverageRating(assetId);

        // (4 + 5 + 3) / 3 = 4.0
        assertEquals(4.0, average, 0.001); // delta for precision
    }
    //edge case
    @Test
    public void testUpdateAverageRating_NoRatings_ShouldReturnZero() {
        String assetId = "emptyAsset";

        double average = ratingService.updateAverageRating(assetId);

        assertEquals(0.0, average, 0.001);
    }
    //clean up database
    @AfterEach
    void cleanUp() {
        ratingRepository.deleteAll();
    }

}