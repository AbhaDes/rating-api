package com.example.ratingapi.mapper;

import com.example.ratingapi.model.Rating;
import com.example.ratingapi.dto.RatingResponseDTO;
import java.time.format.DateTimeFormatter;

public class RatingMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    public static RatingResponseDTO toDTO(Rating rating){
        if(rating == null){
            return null;
        }
        
        RatingResponseDTO dto = new RatingResponseDTO();
        dto.setRatingId(rating.getRatingId());
        dto.setUserId(rating.getUserId());
        dto.setStar(rating.getStar());
        dto.setReview(rating.getReview());
        dto.setTimestamp(
            rating.getTimestamp() != null ? rating.getTimestamp().format(FORMATTER) : null
        );
        return dto;

    }
    
}
