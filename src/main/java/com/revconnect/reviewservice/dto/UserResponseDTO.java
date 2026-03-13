package com.revconnect.reviewservice.dto;

public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private com.revconnect.reviewservice.enums.Handlers role;
    private UserProfileDTO userProfile;

    public UserResponseDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public com.revconnect.reviewservice.enums.Handlers getRole() { return role; }
    public void setRole(com.revconnect.reviewservice.enums.Handlers role) { this.role = role; }

    public UserProfileDTO getUserProfile() { return userProfile; }
    public void setUserProfile(UserProfileDTO userProfile) { this.userProfile = userProfile; }

    public static class UserProfileDTO {
        private String profilepicURL;

        public UserProfileDTO() {}

        public String getProfilepicURL() { return profilepicURL; }
        public void setProfilepicURL(String profilepicURL) { this.profilepicURL = profilepicURL; }
    }
}
