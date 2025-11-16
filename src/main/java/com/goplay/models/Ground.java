package com.goplay.models;

import com.goplay.core.BaseModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Ground Model
 * Represents sports grounds/facilities in the system
 */
public class Ground extends BaseModel {
    private Long id;
    private Long ownerId;
    private String name;
    private String description;
    private String sportType;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private Double pricePerHour;
    private String amenities;
    private String images;
    private Double rating;
    private Integer totalReviews;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "grounds";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSportType() { return sportType; }
    public void setSportType(String sportType) { this.sportType = sportType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public Double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(Double pricePerHour) { this.pricePerHour = pricePerHour; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new ground
     */
    public long create() throws SQLException {
        String query = "INSERT INTO grounds (owner_id, name, description, sport_type, address, city, state, " +
                      "zip_code, price_per_hour, amenities, images, status, created_at, updated_at) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, ownerId, name, description, sportType, address, city, state,
                           zipCode, pricePerHour, amenities, images, status);
    }

    /**
     * Update ground information
     */
    public boolean update() throws SQLException {
        String query = "UPDATE grounds SET name = ?, description = ?, sport_type = ?, address = ?, " +
                      "city = ?, state = ?, zip_code = ?, price_per_hour = ?, amenities = ?, images = ?, " +
                      "status = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, name, description, sportType, address, city, state, zipCode,
                           pricePerHour, amenities, images, status, id) > 0;
    }

    /**
     * Find ground by ID
     */
    public Ground find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToGround(rs);
            }
        }
        return null;
    }

    /**
     * Get all grounds
     */
    public List<Ground> getAll() throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findAll()) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Get approved grounds
     */
    public List<Ground> getApproved() throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findWhere("status = ?", "approved")) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Get grounds by owner
     */
    public List<Ground> getByOwner(long ownerId) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findWhere("owner_id = ?", ownerId)) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Get grounds by sport type
     */
    public List<Ground> getBySportType(String sportType) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findWhere("sport_type = ? AND status = ?", sportType, "approved")) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Get grounds by city
     */
    public List<Ground> getByCity(String city) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findWhere("city = ? AND status = ?", city, "approved")) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Search grounds
     */
    public List<Ground> search(String searchTerm, String city, String sportType) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM grounds WHERE status = 'approved'");
        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            query.append(" AND (name LIKE ? OR description LIKE ?)");
            String pattern = "%" + searchTerm + "%";
            params.add(pattern);
            params.add(pattern);
        }

        if (city != null && !city.isEmpty()) {
            query.append(" AND city = ?");
            params.add(city);
        }

        if (sportType != null && !sportType.isEmpty()) {
            query.append(" AND sport_type = ?");
            params.add(sportType);
        }

        query.append(" ORDER BY rating DESC, total_reviews DESC");

        try (ResultSet rs = executeQuery(query.toString(), params.toArray())) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Get top rated grounds
     */
    public List<Ground> getTopRated(int limit) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        String query = "SELECT * FROM grounds WHERE status = 'approved' " +
                      "ORDER BY rating DESC, total_reviews DESC LIMIT ?";
        try (ResultSet rs = executeQuery(query, limit)) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Update ground rating
     */
    public boolean updateRating(long groundId, double newRating, int newTotalReviews) throws SQLException {
        String query = "UPDATE grounds SET rating = ?, total_reviews = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, newRating, newTotalReviews, groundId) > 0;
    }

    /**
     * Approve ground
     */
    public boolean approve(long id) throws SQLException {
        String query = "UPDATE grounds SET status = 'approved', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Reject ground
     */
    public boolean reject(long id) throws SQLException {
        String query = "UPDATE grounds SET status = 'rejected', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Map ResultSet to Ground object
     */
    private Ground mapResultSetToGround(ResultSet rs) throws SQLException {
        Ground ground = new Ground();
        ground.setId(rs.getLong("id"));
        ground.setOwnerId(rs.getLong("owner_id"));
        ground.setName(rs.getString("name"));
        ground.setDescription(rs.getString("description"));
        ground.setSportType(rs.getString("sport_type"));
        ground.setAddress(rs.getString("address"));
        ground.setCity(rs.getString("city"));
        ground.setState(rs.getString("state"));
        ground.setZipCode(rs.getString("zip_code"));
        ground.setPricePerHour(rs.getDouble("price_per_hour"));
        ground.setAmenities(rs.getString("amenities"));
        ground.setImages(rs.getString("images"));
        ground.setRating(rs.getDouble("rating"));
        ground.setTotalReviews(rs.getInt("total_reviews"));
        ground.setStatus(rs.getString("status"));
        ground.setCreatedAt(rs.getTimestamp("created_at"));
        ground.setUpdatedAt(rs.getTimestamp("updated_at"));
        return ground;
    }
}
