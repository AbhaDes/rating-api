package com.example.ratingapi.model;
import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Table;
import java.util.UUID;
import jakarta.persistence.Column;

@Entity
@Table(
    name = "rating", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"assetId", "userId"})
)
public class Rating {
    private double star; 
    @Column(length = 500)
    private String review; 
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String ratingId;

    @Column(nullable = false)
    private String userId; 
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String assetId;
        
    //no argument constructor
    public Rating(){}
    //constructor
    public Rating(double star, String review, String ratingId, LocalDateTime timestamp, String userId, String assetId){
        this.star = star; 
        this.review = review;
        this.ratingId = ratingId;
        this.timestamp = timestamp;
        this.assetId = assetId;
        this.userId = userId;   
    }

    public Rating(String ratingId, LocalDateTime timestamp){
        this.ratingId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }

    public Rating(double star, String review, String userId, String assetId){
        this.star = star; 
        this.review = review;
        this.userId = userId;
        this.assetId = assetId;
    }

    //getters and setters
    public double getStar(){
        return star; 
    } 

    public String getReview(){
        return review;
    }

    public String getRatingId(){
        return ratingId;
    }

    public LocalDateTime getTimestamp(){
        return timestamp;
    }

    public String getUserId(){
        return userId;
    }

    public String getAssetId(){
        return assetId;
    }

    //setters 
    public void setStar(double star){
        this.star = star;
    }

    public void setReview(String review){
        this.review = review;
    }

    public void setAssetId(String assetId){
        this.assetId = assetId;
    }
    
    public void setUserId(String userId){
        this.userId = userId;
    }

    public void setTimestamp(LocalDateTime timestamp){
        this.timestamp = timestamp;
    }

    //toString method 
    @Override
    public String toString() {
        return "Rating{" +
                "ratingId='" + ratingId + '\'' +
                ", star=" + star +
                ", review='" + review + '\'' +
                ", userId='" + userId + '\'' +
                ", assetId='" + assetId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
    
}
