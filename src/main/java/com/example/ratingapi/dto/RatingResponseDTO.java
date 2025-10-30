package com.example.ratingapi.dto;

public class RatingResponseDTO {
    private String ratingId; 
    private String userId; 
    private double star; 
    private String review;
    private String timestamp;



    //constructor 
    public RatingResponseDTO(){};
    //getters and setter 
    public String getRatingId(){
        return ratingId;
    }

    public void setRatingId(String ratingId){
        this.ratingId = ratingId;
    }

    public String getUserId(){
        return userId;
    }
    public void setUserId(String userId){
        this.userId = userId;
    }

    public String getReview(){
        return review;
    }

    public void setReview(String review){
        this.review = review;
    }

    public double getStar(){
        return star;
    }
    public void setStar(double star){
        this.star = star;

    }

    public String getTimestamp(){
        return timestamp;
    }

    public void setTimestamp(String timestamp){
        this.timestamp = timestamp;
    }
    
}
