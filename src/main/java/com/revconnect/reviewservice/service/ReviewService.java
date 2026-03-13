package com.revconnect.reviewservice.service;

import com.revconnect.reviewservice.client.UserClient;
import com.revconnect.reviewservice.dto.UserResponseDTO;
import com.revconnect.reviewservice.enums.Handlers;
import com.revconnect.reviewservice.model.Review;
import com.revconnect.reviewservice.repository.ReviewRepository;
import com.revconnect.reviewservice.security.UserPrincipal;
import com.revconnect.reviewservice.util.AuthUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserClient userClient;

    public ReviewService(ReviewRepository reviewRepository, UserClient userClient) {
        this.reviewRepository = reviewRepository;
        this.userClient = userClient;
    }

    private UserPrincipal getLoggedUser() {
        return AuthUtil.getLoggedInUser();
    }

    public Review addReview(Long businessUserId, int rating, String comment) {

        UserPrincipal reviewer = getLoggedUser();

        if (reviewer == null) {
            throw new RuntimeException("User not authenticated");
        }

        if (Handlers.Business_Account_User.name().equals(reviewer.getRole())) {
            throw new RuntimeException("Business users cannot give reviews");
        }

        // Validate that the target business user exists and is actually a business account
        UserResponseDTO businessUser;
        try {
            businessUser = userClient.getUserById(businessUserId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch target business user details", e);
        }

        if (businessUser == null || businessUser.getRole() != Handlers.Business_Account_User) {
            throw new RuntimeException("Target user is not a business account");
        }

        Review review = new Review();
        review.setRating(rating);
        review.setComment(comment);
        review.setBusinessUserId(businessUserId);
        review.setReviewerId(reviewer.getId());

        Review savedReview = reviewRepository.save(review);
        
        // Populate transient fields before returning
        return populateTransientFields(savedReview);
    }

    public List<Review> getBusinessReviews() {
        UserPrincipal businessUser = getLoggedUser();

        if (businessUser == null || !Handlers.Business_Account_User.name().equals(businessUser.getRole())) {
            throw new RuntimeException("Only business users can view reviews via this endpoint");
        }

        List<Review> reviews = reviewRepository.findByBusinessUserId(businessUser.getId());
        return reviews.stream().map(this::populateTransientFields).collect(Collectors.toList());
    }

    public List<Review> getReviewsByBusinessUserId(Long businessUserId) {
        // Validate target user exists
        try {
            userClient.getUserById(businessUserId);
        } catch (Exception e) {
            throw new RuntimeException("Target user not found", e);
        }

        List<Review> reviews = reviewRepository.findByBusinessUserId(businessUserId);
        return reviews.stream().map(this::populateTransientFields).collect(Collectors.toList());
    }

    public String deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        reviewRepository.delete(review);
        return "Review deleted successfully";
    }

    /**
     * Calls the UserClient to map ID -> Username/ProfilePic for frontend display.
     */
    private Review populateTransientFields(Review review) {
        try {
            // Fetch reviewer details
            UserResponseDTO reviewerDTO = userClient.getUserById(review.getReviewerId());
            if (reviewerDTO != null) {
                review.setReviewerUsername(reviewerDTO.getUsername());
                if (reviewerDTO.getUserProfile() != null) {
                    review.setReviewerProfilePic(reviewerDTO.getUserProfile().getProfilepicURL());
                }
            }

            // Fetch business user details
            UserResponseDTO businessDTO = userClient.getUserById(review.getBusinessUserId());
            if (businessDTO != null) {
                review.setBusinessUsername(businessDTO.getUsername());
            }

        } catch (Exception e) {
            System.err.println("Warning: Could not fetch user details for review " + review.getId());
        }

        return review;
    }
}
