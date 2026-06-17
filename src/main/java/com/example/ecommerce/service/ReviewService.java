package com.example.ecommerce.service;

import com.example.ecommerce.dto.AiAnalysisResult;
import com.example.ecommerce.entity.Review;
import com.example.ecommerce.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private GeminiIntegrationService aiService;

    public Review processAndSaveReview(String productName, String content) {
        AiAnalysisResult aiResult = aiService.analyzeReview(content);

        Review review = new Review();
        review.setProductName(productName);
        review.setContent(content);
        review.setSentiment(aiResult.getSentiment());
        
        String keywordsString = String.join(", ", aiResult.getKeywords());
        review.setKeywords(keywordsString);
        
        review.setCreatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findByOrderByCreatedAtDesc();
    }
}