package com.revconnect.reviewservice.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating;
    private String comment;
    private LocalDateTime createdAt;

    // Decoupled from User-Service Models
    @Column(name = "business_user_id", nullable = false)
    private Long businessUserId;

    @Column(name = "reviewer_id", nullable = false)
    private Long reviewerId;

    // These fields will be populated by the ReviewService via FeignClient
    // before sending the response to the frontend.
    @Transient private String businessUsername;
    @Transient private String reviewerUsername;
    @Transient private String reviewerProfilePic;

    public Review() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public Long getBusinessUserId() { return businessUserId; }
    public Long getReviewerId() { return reviewerId; }

    public String getBusinessUsername() { return businessUsername; }
    public String getReviewerUsername() { return reviewerUsername; }
    public String getReviewerProfilePic() { return reviewerProfilePic; }

    public void setId(Long id) { this.id = id; }
    public void setRating(int rating) { this.rating = rating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void setBusinessUserId(Long businessUserId) { this.businessUserId = businessUserId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public void setBusinessUsername(String businessUsername) { this.businessUsername = businessUsername; }
    public void setReviewerUsername(String reviewerUsername) { this.reviewerUsername = reviewerUsername; }
    public void setReviewerProfilePic(String reviewerProfilePic) { this.reviewerProfilePic = reviewerProfilePic; }
}
