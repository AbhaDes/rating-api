package com.example.ratingapi.repository;
import com.example.ratingapi.model.AssetRatingSummary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRatingSummaryRepository extends JpaRepository<AssetRatingSummary, String> {
    
}