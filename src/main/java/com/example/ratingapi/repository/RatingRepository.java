package com.example.ratingapi.repository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ratingapi.model.Rating;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Repository
public interface RatingRepository extends JpaRepository<Rating, String> {

    //1. Check if user has already rated a specific asset
    boolean existsByAssetIdAndUserId(String assetId, String userId);

    //2. To display all ratings for an asset 
    List<Rating> findByAssetId(String assetId);

    //3. To display all ratings by the user
    List<Rating> findByUserId(String userId);

    //4. To return a specific rating by the user 
    Optional<Rating> findByAssetIdAndUserId(String userId, String assetId);

    //4. Delete a user's rating for all asset
    void deleteByUserId(String userId);

    //5. Delete a user's rating for an asset
    void deleteByUserIdAndAssetId(String userId, String assetId);
    
    //6. Sort the reviews for an asset
    List<Rating> findAllByAssetId(String assetId, Sort sort);

    //7. I have no idea what this method is for 
    Page<Rating> findAllByAssetId(String assetId, Pageable pageable);

    
    
}
