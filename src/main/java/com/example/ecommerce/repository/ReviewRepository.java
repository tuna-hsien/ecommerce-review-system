package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    // 依時間倒序排列 (已移除 All 避免 IDE 誤判)
    List<Review> findByOrderByCreatedAtDesc();
}