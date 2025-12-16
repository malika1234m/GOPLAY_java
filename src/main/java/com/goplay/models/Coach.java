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
    private Integer sportCategoryId;
    private Integer experienceYears;
    private Double hourlyRate;
    private String bio;
    private String specializations;
    private String certifications;
    private Double rating;
    private Integer totalReviews;
    private Integer totalSessions;
    private String availabilitySchedule;
    private String location;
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

    public Integer getSportCategoryId() { return sportCategoryId; }
    public void setSportCategoryId(Integer sportCategoryId) { this.sportCategoryId = sportCategoryId; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getSpecializations() { return specializations; }
    public void setSpecializations(String specializations) { this.specializations = specializations; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public Integer getTotalSessions() { return totalSessions; }
    public void setTotalSessions(Integer totalSessions) { this.totalSessions = totalSessions; }

    public String getAvailabilitySchedule() { return availabilitySchedule; }
    public void setAvailabilitySchedule(String availabilitySchedule) { this.availabilitySchedule = availabilitySchedule; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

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
        String query = "INSERT INTO coaches (user_id, sport_category_id, experience_years, hourly_rate, bio, " +
                      "specializations, certifications, availability_schedule, location, status) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeInsert(query, userId, sportCategoryId, experienceYears, hourlyRate, bio,
                           specializations, certifications, availabilitySchedule, location, status);
    }

    /**
     * Update coach information
     */
    public boolean update() throws SQLException {
        String query = "UPDATE coaches SET sport_category_id = ?, experience_years = ?, hourly_rate = ?, bio = ?, " +
                      "specializations = ?, certifications = ?, availability_schedule = ?, location = ?, status = ? WHERE id = ?";
        return executeUpdate(query, sportCategoryId, experienceYears, hourlyRate, bio, specializations,
                           certifications, availabilitySchedule, location, status, id) > 0;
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
     * Get active coaches
     */
    public List<Coach> getApproved() throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        try (ResultSet rs = findWhere("status = ?", "active")) {
            while (rs.next()) {
                coaches.add(mapResultSetToCoach(rs));
            }
        }
        return coaches;
    }

    /**
     * Get coaches by sport category
     */
    public List<Coach> getBySportCategory(int sportCategoryId) throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        try (ResultSet rs = findWhere("sport_category_id = ? AND status = ?", sportCategoryId, "active")) {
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
        String query = "SELECT * FROM coaches WHERE status = 'active' ORDER BY rating DESC, total_reviews DESC LIMIT ?";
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
                      "WHERE (u.full_name LIKE ? OR c.specializations LIKE ? OR c.bio LIKE ?) " +
                      "AND c.status = 'active'";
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
        String query = "UPDATE coaches SET rating = ?, total_reviews = ? WHERE id = ?";
        return executeUpdate(query, newRating, newTotalReviews, coachId) > 0;
    }

    /**
     * Activate coach
     */
    public boolean activate(long id) throws SQLException {
        String query = "UPDATE coaches SET status = 'active' WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Deactivate coach
     */
    public boolean deactivate(long id) throws SQLException {
        String query = "UPDATE coaches SET status = 'inactive' WHERE id = ?";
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
        coach.setSportCategoryId(rs.getInt("sport_category_id"));
        coach.setExperienceYears(rs.getInt("experience_years"));
        coach.setHourlyRate(rs.getDouble("hourly_rate"));
        coach.setBio(rs.getString("bio"));
        coach.setSpecializations(rs.getString("specializations"));
        coach.setCertifications(rs.getString("certifications"));
        coach.setRating(rs.getDouble("rating"));
        coach.setTotalReviews(rs.getInt("total_reviews"));
        coach.setTotalSessions(rs.getInt("total_sessions"));
        coach.setAvailabilitySchedule(rs.getString("availability_schedule"));
        coach.setLocation(rs.getString("location"));
        coach.setStatus(rs.getString("status"));
        coach.setCreatedAt(rs.getTimestamp("created_at"));
        coach.setUpdatedAt(rs.getTimestamp("updated_at"));
        return coach;
    }
}
