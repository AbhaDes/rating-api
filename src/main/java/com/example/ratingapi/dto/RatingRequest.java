package com.example.ratingapi.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;





public class RatingRequest {
    @NotNull(message = "Star must have a value above 0.")
    @Min(1)
    @Max(5)
    private Double star;

    @Size(max = 500, message = "Review must not exceed 500 characters")
    private String review;
    
    

    public double getStar(){
        return star;
    }
    public void setStar(double star){
        this.star = star;
    }

    public String getReview(){
        return review;
    }

    public void setReview(String review){
        this.review = review;
    }
}
