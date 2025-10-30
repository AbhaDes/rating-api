package com.example.ratingapi.service;
import com.example.ratingapi.repository.AssetRatingSummaryRepository;
import com.example.ratingapi.repository.RatingRepository;
import com.example.ratingapi.model.Rating;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.NoSuchElementException;
import com.example.ratingapi.model.FilterType;
import org.springframework.stereotype.Service;
import com.example.ratingapi.dto.RatingRequest;
import com.example.ratingapi.dto.RatingResponseDTO;
import com.example.ratingapi.mapper.RatingMapper;
import java.time.LocalDateTime;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import com.example.ratingapi.model.AssetRatingSummary;

@Service
public class RatingService {
    @Autowired
    private final AssetRatingSummaryRepository assetRatingSummaryRepository;

    
    @Autowired 
    private final RatingRepository ratingRepository;
    private static final Logger logger = LoggerFactory.getLogger(RatingService.class);

    
    public RatingService(RatingRepository ratingRepository, AssetRatingSummaryRepository assetRatingSummaryRepository){
        this.ratingRepository = ratingRepository;
        this.assetRatingSummaryRepository = assetRatingSummaryRepository;

    }


    //METHODS 
    /**
    * Adds a new rating for the given asset by the currently authenticated user.
    * This method performs the following steps:
    *   Retrieves the authenticated user ID from the security context
    *   Checks if the user has already rated the specified asset
    *   Creates and saves a new {@link Rating} entity in the database
    *   Automatically updates the average rating for the asset and persists it in the summary table
    *
    * @param assetId the ID of the asset to which the rating belongs
    * @param request the rating details (star and review) provided by the user
    * @return a {@link RatingResponseDTO} representing the saved rating
    * @throws IllegalArgumentException if the user has already submitted a rating for the given asset
    */
    //1.Adding a ratings
    public RatingResponseDTO addRating(String assetId, RatingRequest request){
        logger.info("Entering addRating() for assetId: {}",  assetId);

        //1. get the userId from the request
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Authenticated userId from SecurityContext: {}", userId);

        //2. Check if the user has already rated the object 
        if(ratingRepository.existsByAssetIdAndUserId(assetId, userId)){
            logger.warn("Duplicate rating attempt by user {} for asset {}", userId, assetId);
            throw new IllegalArgumentException("Rating by user " + userId + " already exists for " + assetId);
        }

        //3. Populate the new rating
        Rating rating = new Rating(request.getStar(), request.getReview(), userId, assetId);

        //4. Save the rating
        rating.setTimestamp(LocalDateTime.now()); 
        Rating savedRating = ratingRepository.save(rating);
        logger.info("Successfully saved rating: userId={}, assetId={}, star={}",
            userId, assetId, request.getStar());
        
        //5. Update Average Rating 
        double average = updateAverageRating(assetId);
        logger.info("Update average rating for asset {} is {}", assetId, average);

        return RatingMapper.toDTO(savedRating);
    }
    /**
     * Updates a rating for the given asset by the currently authenticated user
     * This method performs the following steps:
     *   Retrieves the authenticated userId from the security context
     *   Checks if the user has already rated for the specified asset
     *   Updates and saves a new {@link Rating} in the database
     *   Automatically updates the average rating for the asset and persists it in the summary table
     *    
     * @param assetId the id of the asset to which the rating belongs
     * @param request the rating details (updated star and review) provided by the user
     * @return a {@link RatingResponseDTO} representing the updated rating
     * @throws NoSuchElementExcpetion if the user has not already rated the asset
     */
    //2. Updating the Rating
    public RatingResponseDTO updateRating(String assetId, RatingRequest request){
        logger.info("Starting the update rating method for the assetId: '{}", assetId);
        
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Authenticated userId from SecurityContext: {}", userId);
        
        //1. Check if a rating by the user exists for assetId 
        Rating rating = ratingRepository.findByAssetIdAndUserId(assetId, SecurityContextHolder.getContext().getAuthentication().getName())
            .orElseThrow(() -> new NoSuchElementException(
                    "Rating not found for user " + userId + " and asset " + assetId));

        //2. Update the rating with the request body
        logger.info("Adding new fields to user: {} rating", userId);
        rating.setStar(request.getStar());
        rating.setReview(request.getReview());
        rating.setTimestamp(LocalDateTime.now());
        
        //3. Save updated review to repository
        Rating updated = ratingRepository.save(rating);
        logger.info("Successfully saved rating: userId={}, assetId={}, star={}",
            userId, assetId);

        //4. update the average rating 
        double average = updateAverageRating(assetId);
        logger.info("Update average rating for asset {} is {}", assetId, average);

        return RatingMapper.toDTO(updated);

    }
    //3. Deleting the rating
    /**
     * Deletes a rating for the given asset by a currently authenticated user
     * This method performs the following steps:
     *    Retrieves the authenticated userId from the security context
     *    Checks if the user has rated for the specified asset
     *    Deletes the {@link Rating} if it exists and updates the database
     *    Automatically updates the average rating for the asset and persists it in the summary table 
     * @param assetId the id of the asset to which the rating belongs 
     * @param userId the id of the authenticated user to find the rating
     * @return a 200OK response
     * @throws NoSuchElementException if the user has not rated the asset
     */
    public void deleteRating(String assetId){
        //get the asset from the repository
        logger.info("Entering the deleteRating method");
        
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Authenticated userId from SecurityContext: {}", userId);
        //1. Check if the rating by the user exists for the assetId 
        Rating rating = ratingRepository.findByAssetIdAndUserId(assetId, userId)
            .orElseThrow(() -> new NoSuchElementException(
                    "Rating not found for user " + userId + " and asset " + assetId));

        //2. Delete the rating if the userid exists
        ratingRepository.delete(rating);
        logger.info("Successfully deleted rating for user {} in asset {}", userId, assetId);

        //3. Update average rating 
        double average = updateAverageRating(assetId);
        logger.info("Update average rating for asset {} is {}", assetId, average); 
    }


    //4. Sorting/Filtering the rating
    /**
    * Retrieves a paginated and sorted list of ratings for a specific asset.
    *
    * Applies sorting based on the provided {@link FilterType}, which can be:
    * HIGHEST (by star descending), LOWEST (by star ascending), OLDEST (by timestamp ascending),
    * or NEWEST (by timestamp descending). Throws an exception if the filter is missing or invalid.
    *
    * @param assetId the ID of the asset for which ratings are to be fetched
    * @param page the page number to retrieve (0-based)
    * @param size the number of ratings per page
    * @param filter the sorting criteria to apply to the results
    * @return a {@link Page} of sorted {@link Rating} objects
    * @throws IllegalArgumentException if filter is null or invalid
    */
    public Page<Rating> getRatingsWithPagination(String assetId, int page, int size, FilterType filter) {
        if(filter == null){
            throw new IllegalArgumentException("Please enter the filter you would like to sort with");

        }
        logger.info("Getting paginated ratings for assetId: {}, page: {}, size: {}, sortBy: {}", assetId, page, size, filter);

        Sort sort;

        switch (filter) {
            case HIGHEST:
                sort = Sort.by(Sort.Direction.DESC, "star");
                break;
            case LOWEST: 
                sort = Sort.by(Sort.Direction.ASC, "star");
                break;
            case OLDEST: 
                sort = Sort.by(Sort.Direction.ASC, "timestamp");
                break;
            case NEWEST: 
                sort = Sort.by(Sort.Direction.DESC, "timestamp");
                break;
            default :
                logger.warn("Invalid sort field '{}' for asset '{}'", filter, assetId);
                throw new IllegalArgumentException("Invalid sort field: " + filter);         // or throw an exception if preferred
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Rating> result = ratingRepository.findAllByAssetId(assetId, pageable);
        logger.info("Successfully fetched ratings for asset {}", assetId);

        return result;
        
    }
    /**
    * Recalculates and updates the average rating for a given asset.
    *
    * This method fetches all ratings associated with the specified asset ID, calculates the
    * average score using Java streams, and then stores the result in the {@link AssetRatingSummary}
    * table. If no ratings exist for the asset, it logs a warning and returns {@code 0.0}.
    *
    * @param assetId the unique identifier of the asset whose average rating needs to be updated
    * @return the newly calculated average rating for the asset, or {@code 0.0} if no ratings exist
    */
    
    //5. Updating the average Rating score
    public double updateAverageRating(String assetId){
        logger.info("Updating the average rating for asset {}", assetId);

        List<Rating> ratings = ratingRepository.findByAssetId(assetId);

        if(ratings.isEmpty()){
            logger.warn("Any reviews for asset {} have not been submitted", assetId);
            return 0.0;
        }
        //2. Calculate the average rating using streams
        double average = ratings.stream().mapToDouble(Rating :: getStar).average().orElse(0.0);

        logger.info("Calculated average rating for asset {} : {}", assetId, average);

        //Save or update to summary table 
        AssetRatingSummary summary = assetRatingSummaryRepository.findById(assetId)
            .orElse(new AssetRatingSummary(assetId, 0.0, 0)); // default count
        
        summary.setAssetId(assetId);
        summary.setAverageRating(average);

        assetRatingSummaryRepository.save(summary);
        logger.info("Updated summary: assetId ={}, average ={}", assetId, average);

        return average;
    }

    /**
    * Retrieves all ratings associated with the given asset ID.
    *
    * This method queries the repository for all Rating entries linked to the specified
    * assetId. If no ratings are found, it returns {@code null} and logs a warning.
    * Otherwise, it returns the list of ratings.
    *
    * @param assetId the ID of the asset for which ratings are being retrieved
    * @return a list of {@link Rating} objects if found; {@code null} if no ratings exist
    */
    //6. Function to get all ratings for an asset 
    public List<Rating> getRatings(String assetId){
        //first check if ratings for assetId actually exist 
        logger.info("Entering the getRatings() method for asset {}", assetId);
        List<Rating> ratings = ratingRepository.findByAssetId(assetId);

        if(ratings.isEmpty()){
            logger.warn("Any reviews for asset {} have not been submitted", assetId);
            return null;
        }else{
            return ratings;
        }

    }
    /**
    * Retrieves the cached average rating for the given asset ID.
    *
    * This method looks up the average rating stored in the {@link AssetRatingSummary} table
    * for the specified asset. If no entry exists for the asset, it returns {@code 0.0}.
    *
    * @param assetId the ID of the asset whose average rating is requested
    * @return the average rating for the asset, or {@code 0.0} if no ratings are found
    */
    //7. Function to get averageRating
    public double getAverageRating(String assetId) {
    logger.info("Fetching cached average rating for asset {}", assetId);
    return assetRatingSummaryRepository.findById(assetId)
        .map(AssetRatingSummary::getAverageRating)
        .orElse(0.0);
}
}
