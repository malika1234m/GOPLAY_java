package com.goplay.models;

import com.goplay.core.BaseModel;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * User Model
 * Represents users in the system
 */
public class User extends BaseModel {
    private Long id;
    private String username;
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String role;
    private String profileImage;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "users";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new user
     */
    public long create() throws SQLException {
        String hashedPassword = BCrypt.hashpw(this.password, BCrypt.gensalt());
        String query = "INSERT INTO users (username, email, password, full_name, phone, role, created_at, updated_at) " +
                      "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, username, email, hashedPassword, fullName, phone, role);
    }

    /**
     * Update user information
     */
    public boolean update() throws SQLException {
        String query = "UPDATE users SET username = ?, email = ?, full_name = ?, phone = ?, " +
                      "profile_image = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, username, email, fullName, phone, profileImage, id) > 0;
    }

    /**
     * Update user password
     */
    public boolean updatePassword(String newPassword) throws SQLException {
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        String query = "UPDATE users SET password = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, hashedPassword, id) > 0;
    }

    /**
     * Find user by ID
     */
    public User find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        }
        return null;
    }

    /**
     * Find user by email
     */
    public User findByEmail(String email) throws SQLException {
        try (ResultSet rs = findWhere("email = ?", email)) {
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        }
        return null;
    }

    /**
     * Find user by username
     */
    public User findByUsername(String username) throws SQLException {
        try (ResultSet rs = findWhere("username = ?", username)) {
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        }
        return null;
    }

    /**
     * Get all users
     */
    public List<User> getAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (ResultSet rs = findAll()) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * Get users by role
     */
    public List<User> getByRole(String role) throws SQLException {
        List<User> users = new ArrayList<>();
        try (ResultSet rs = findWhere("role = ?", role)) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * Verify password
     */
    public boolean verifyPassword(String password) {
        return BCrypt.checkpw(password, this.password);
    }

    /**
     * Authenticate user
     */
    public User authenticate(String emailOrUsername, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE (email = ? OR username = ?) AND deleted_at IS NULL";
        try (ResultSet rs = executeQuery(query, emailOrUsername, emailOrUsername)) {
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                if (BCrypt.checkpw(password, user.getPassword())) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Check if email exists
     */
    public boolean emailExists(String email) throws SQLException {
        return countWhere("email = ?", email) > 0;
    }

    /**
     * Check if username exists
     */
    public boolean usernameExists(String username) throws SQLException {
        return countWhere("username = ?", username) > 0;
    }

    /**
     * Delete user (soft delete)
     */
    public boolean deleteUser(long id) throws SQLException {
        String query = "UPDATE users SET deleted_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Restore deleted user
     */
    public boolean restore(long id) throws SQLException {
        String query = "UPDATE users SET deleted_at = NULL WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Get user statistics
     */
    public long countByRole(String role) throws SQLException {
        return countWhere("role = ? AND deleted_at IS NULL", role);
    }

    /**
     * Search users
     */
    public List<User> search(String searchTerm) throws SQLException {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM users WHERE (username LIKE ? OR email LIKE ? OR full_name LIKE ?) " +
                      "AND deleted_at IS NULL";
        String pattern = "%" + searchTerm + "%";
        try (ResultSet rs = executeQuery(query, pattern, pattern, pattern)) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * Get paginated users
     */
    public List<User> getPaginated(int page, int perPage) throws SQLException {
        List<User> users = new ArrayList<>();
        int offset = (page - 1) * perPage;
        String query = "SELECT * FROM users WHERE deleted_at IS NULL ORDER BY created_at DESC LIMIT ? OFFSET ?";
        try (ResultSet rs = executeQuery(query, perPage, offset)) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * Map ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setProfileImage(rs.getString("profile_image"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
