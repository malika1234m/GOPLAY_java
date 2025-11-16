package com.goplay.models;

import com.goplay.core.BaseModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Coach Model
 * Represents coaches in the system
 */
public class Coach extends BaseModel {
    private Long id;
    private Long userId;
    private String specialization;
    private String bio;
    private Integer experience;
    private String certifications;
    private Double rating;
    private Integer totalReviews;
    private Double hourlyRate;
    private String availability;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "coaches";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new coach
     */
    public long create() throws SQLException {
        String query = "INSERT INTO coaches (user_id, specialization, bio, experience, certifications, " +
                      "hourly_rate, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, userId, specialization, bio, experience, certifications, hourlyRate, status);
    }

    /**
     * Update coach information
     */
    public boolean update() throws SQLException {
        String query = "UPDATE coaches SET specialization = ?, bio = ?, experience = ?, certifications = ?, " +
                      "hourly_rate = ?, availability = ?, status = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, specialization, bio, experience, certifications, hourlyRate,
                           availability, status, id) > 0;
    }

    /**
     * Find coach by ID
     */
    public Coach find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToCoach(rs);
            }
        }
        return null;
    }

    /**
     * Find coach by user ID
     */
    public Coach findByUserId(long userId) throws SQLException {
        try (ResultSet rs = findWhere("user_id = ?", userId)) {
            if (rs.next()) {
                return mapResultSetToCoach(rs);
            }
        }
        return null;
    }

    /**
     * Get all coaches
     */
    public List<Coach> getAll() throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        try (ResultSet rs = findAll()) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Get approved coaches
     */
    public List<Coach> getApproved() throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        try (ResultSet rs = findWhere("status = ?", "approved")) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Get coaches by specialization
     */
    public List<Coach> getBySpecialization(String specialization) throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        try (ResultSet rs = findWhere("specialization = ? AND status = ?", specialization, "approved")) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Get top rated coaches
     */
    public List<Coach> getTopRated(int limit) throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        String query = "SELECT * FROM coaches WHERE status = 'approved' ORDER BY rating DESC, total_reviews DESC LIMIT ?";
        try (ResultSet rs = executeQuery(query, limit)) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Search coaches
     */
    public List<Coach> search(String searchTerm) throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        String query = "SELECT c.* FROM coaches c " +
                      "JOIN users u ON c.user_id = u.id " +
                      "WHERE (u.full_name LIKE ? OR c.specialization LIKE ? OR c.bio LIKE ?) " +
                      "AND c.status = 'approved'";
        String pattern = "%" + searchTerm + "%";
        try (ResultSet rs = executeQuery(query, pattern, pattern, pattern)) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Update coach rating
     */
    public boolean updateRating(long coachId, double newRating, int newTotalReviews) throws SQLException {
        String query = "UPDATE coaches SET rating = ?, total_reviews = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, newRating, newTotalReviews, coachId) > 0;
    }

    /**
     * Approve coach
     */
    public boolean approve(long id) throws SQLException {
        String query = "UPDATE coaches SET status = 'approved', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Reject coach
     */
    public boolean reject(long id) throws SQLException {
        String query = "UPDATE coaches SET status = 'rejected', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Get coach with user details
     */
    public Coach getWithUserDetails(long coachId) throws SQLException {
        String query = "SELECT c.*, u.full_name, u.email, u.phone, u.profile_image " +
                      "FROM coaches c " +
                      "JOIN users u ON c.user_id = u.id " +
                      "WHERE c.id = ?";
        try (ResultSet rs = executeQuery(query, coachId)) {
            if (rs.next()) {
                return mapResultSetToCoach(rs);
            }
        }
        return null;
    }

    /**
     * Map ResultSet to Coach object
     */
    private Coach mapResultSetToCoach(ResultSet rs) throws SQLException {
        Coach coach = new Coach();
        coach.setId(rs.getLong("id"));
        coach.setUserId(rs.getLong("user_id"));
        coach.setSpecialization(rs.getString("specialization"));
        coach.setBio(rs.getString("bio"));
        coach.setExperience(rs.getInt("experience"));
        coach.setCertifications(rs.getString("certifications"));
        coach.setRating(rs.getDouble("rating"));
        coach.setTotalReviews(rs.getInt("total_reviews"));
        coach.setHourlyRate(rs.getDouble("hourly_rate"));
        coach.setAvailability(rs.getString("availability"));
        coach.setStatus(rs.getString("status"));
        coach.setCreatedAt(rs.getTimestamp("created_at"));
        coach.setUpdatedAt(rs.getTimestamp("updated_at"));
        return coach;
    }
}
