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
    private Integer sportCategoryId;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private Double latitude;
    private Double longitude;
    private Double hourlyRate;
    private Integer capacity;
    private String amenities;
    private String images;
    private String rules;
    private Double rating;
    private Integer totalReviews;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "sports_facilities";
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

    public Integer getSportCategoryId() { return sportCategoryId; }
    public void setSportCategoryId(Integer sportCategoryId) { this.sportCategoryId = sportCategoryId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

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
        String query = "INSERT INTO sports_facilities (owner_id, name, description, sport_category_id, address, city, state, " +
                      "postal_code, country, latitude, longitude, hourly_rate, capacity, amenities, images, rules, status) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeInsert(query, ownerId, name, description, sportCategoryId, address, city, state,
                           postalCode, country, latitude, longitude, hourlyRate, capacity, amenities, images, rules, status);
    }

    /**
     * Update ground information
     */
    public boolean update() throws SQLException {
        String query = "UPDATE sports_facilities SET name = ?, description = ?, sport_category_id = ?, address = ?, " +
                      "city = ?, state = ?, postal_code = ?, country = ?, latitude = ?, longitude = ?, hourly_rate = ?, " +
                      "capacity = ?, amenities = ?, images = ?, rules = ?, status = ? WHERE id = ?";
        return executeUpdate(query, name, description, sportCategoryId, address, city, state, postalCode,
                           country, latitude, longitude, hourlyRate, capacity, amenities, images, rules, status, id) > 0;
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
    public List<Ground> getBySportType(int sportCategoryId) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        try (ResultSet rs = findWhere("sport_category_id = ? AND status = ?", sportCategoryId, "active")) {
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
        try (ResultSet rs = findWhere("city = ? AND status = ?", city, "active")) {
            while (rs.next()) {
                grounds.add(mapResultSetToGround(rs));
            }
        }
        return grounds;
    }

    /**
     * Search grounds
     */
    public List<Ground> search(String searchTerm, String city, Integer sportCategoryId) throws SQLException {
        List<Ground> grounds = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM sports_facilities WHERE status = 'active'");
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

        if (sportCategoryId != null) {
            query.append(" AND sport_category_id = ?");
            params.add(sportCategoryId);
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
        String query = "SELECT * FROM sports_facilities WHERE status = 'active' " +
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
        String query = "UPDATE sports_facilities SET rating = ?, total_reviews = ? WHERE id = ?";
        return executeUpdate(query, newRating, newTotalReviews, groundId) > 0;
    }

    /**
     * Activate ground
     */
    public boolean activate(long id) throws SQLException {
        String query = "UPDATE sports_facilities SET status = 'active' WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Deactivate ground
     */
    public boolean deactivate(long id) throws SQLException {
        String query = "UPDATE sports_facilities SET status = 'inactive' WHERE id = ?";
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
        ground.setSportCategoryId(rs.getInt("sport_category_id"));
        ground.setAddress(rs.getString("address"));
        ground.setCity(rs.getString("city"));
        ground.setState(rs.getString("state"));
        ground.setPostalCode(rs.getString("postal_code"));
        ground.setCountry(rs.getString("country"));
        ground.setLatitude(rs.getObject("latitude") != null ? rs.getDouble("latitude") : null);
        ground.setLongitude(rs.getObject("longitude") != null ? rs.getDouble("longitude") : null);
        ground.setHourlyRate(rs.getDouble("hourly_rate"));
        ground.setCapacity(rs.getObject("capacity") != null ? rs.getInt("capacity") : null);
        ground.setAmenities(rs.getString("amenities"));
        ground.setImages(rs.getString("images"));
        ground.setRules(rs.getString("rules"));
        ground.setRating(rs.getDouble("rating"));
        ground.setTotalReviews(rs.getInt("total_reviews"));
        ground.setStatus(rs.getString("status"));
        ground.setCreatedAt(rs.getTimestamp("created_at"));
        ground.setUpdatedAt(rs.getTimestamp("updated_at"));
        return ground;
    }
}
