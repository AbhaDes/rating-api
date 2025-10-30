package com.example.ratingapi.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;


@Entity
public class AssetRatingSummary {

    @Id
    private String assetId;

    private double averageRating;

    private int ratingCount; 

    //empty constructor
    public AssetRatingSummary(){}

    //constructor 
    public AssetRatingSummary(String assetId, double averageRating, int ratingCount){
        this.assetId = assetId;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
    }


    //getters and setters 
    public String getAssetId(){
        return assetId;
    }

    public void setAssetId(String assetId){
        this.assetId = assetId;
    }

    public double getAverageRating(){
        return averageRating;
    }

    public void setAverageRating(double averageRating){
        this.averageRating = averageRating;
    }

    public int getRatingCount(){
        return ratingCount;
    }

    public void setRatingCount(int ratingCount){
        this.ratingCount = ratingCount;
    }
    
}
