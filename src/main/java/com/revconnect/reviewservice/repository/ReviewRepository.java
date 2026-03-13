package com.revconnect.reviewservice.repository;

import com.revconnect.reviewservice.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBusinessUserId(Long businessUserId);

    long countByBusinessUserId(Long businessUserId);
}
