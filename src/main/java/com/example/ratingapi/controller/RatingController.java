package com.example.ratingapi.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.ratingapi.dto.RatingRequest;
import com.example.ratingapi.dto.RatingResponseDTO;
import com.example.ratingapi.mapper.RatingMapper;
import com.example.ratingapi.model.Rating;
import com.example.ratingapi.service.RatingService;
import org.springframework.data.domain.Page;
import com.example.ratingapi.model.FilterType;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;


@RestController 
@Validated
@RequestMapping("/assets")

public class RatingController {
    private final RatingService ratingService;
    private static final Logger logger = LoggerFactory.getLogger(RatingController.class);
    

   
    public RatingController(RatingService ratingService){
        this.ratingService = ratingService;
         
    }

    //add new rating
    @PostMapping("/{assetId}/ratings")
    public ResponseEntity<RatingResponseDTO> addRating(@PathVariable String assetId, @Valid @RequestBody RatingRequest request) {
        //sanity check 
        logger.info("POST/ratings endpoint was hit");

        logger.info("Calling the service layer to addrating");
        RatingResponseDTO created = ratingService.addRating(assetId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }


    //update ratings
    @PutMapping("{assetId}/ratings")
    public ResponseEntity<RatingResponseDTO> updateRating(@PathVariable String assetId, @Valid @RequestBody RatingRequest request){ 

        logger.info("Getting username, review and rating for assetId '{}'", assetId);
        
        logger.info("Calling the update Rating method for assetId '{}'", assetId);
        RatingResponseDTO updated = ratingService.updateRating(assetId, request);
        return ResponseEntity.ok(updated);

    }
    //delete rating 
    @DeleteMapping("{assetId}/ratings")
    public ResponseEntity<Void> deleteRating(@PathVariable String assetId){
        logger.info("Entered the deleteRating method in the service class for asset{}", assetId);
        //takes in the user from the token in the service part

        ratingService.deleteRating(assetId);
        return ResponseEntity.noContent().build();

    }

    @GetMapping("/{assetId}/rating")
    public ResponseEntity<List<RatingResponseDTO>>getRatings(@PathVariable String assetId,@RequestParam (defaultValue = "0") int page,
    @RequestParam (defaultValue = "10") int size, @RequestParam (defaultValue = "NEWEST") FilterType filter) {
    // use these values to build PageRequest and call service method

    logger.info("📥 Incoming request for ratings of asset {}", assetId);
    logger.info("Pagination - page: {}, size: {}, sortBy: {}", page, size, filter);

    Page<Rating> ratingPage = ratingService.getRatingsWithPagination(assetId, page, size, filter);

    List<RatingResponseDTO> responseDTOs = ratingPage
        .stream()
        .map(RatingMapper::toDTO)
        .toList();

    return ResponseEntity.ok(responseDTOs);
    }
    
    @GetMapping("/{assetId}/average-rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable String assetId) {
        logger.info("GET request for average rating of asset {}", assetId);
        double average = ratingService.getAverageRating(assetId);
        return ResponseEntity.ok(average);
    }
    
}
