package com.goplay.models;

import com.goplay.core.BaseModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking Model
 * Represents bookings for grounds and coaches
 */
public class Booking extends BaseModel {
    private Long id;
    private Long userId;
    private Long groundId;
    private Long coachId;
    private String bookingType;
    private Timestamp bookingDate;
    private String timeSlot;
    private Integer duration;
    private Double totalAmount;
    private String status;
    private String paymentStatus;
    private Long paymentId;
    private String notes;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "bookings";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getGroundId() { return groundId; }
    public void setGroundId(Long groundId) { this.groundId = groundId; }

    public Long getCoachId() { return coachId; }
    public void setCoachId(Long coachId) { this.coachId = coachId; }

    public String getBookingType() { return bookingType; }
    public void setBookingType(String bookingType) { this.bookingType = bookingType; }

    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new booking
     */
    public long create() throws SQLException {
        String query = "INSERT INTO bookings (user_id, ground_id, coach_id, booking_type, booking_date, " +
                      "time_slot, duration, total_amount, status, payment_status, payment_id, notes, " +
                      "created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, userId, groundId, coachId, bookingType, bookingDate, timeSlot,
                           duration, totalAmount, status, paymentStatus, paymentId, notes);
    }

    /**
     * Update booking
     */
    public boolean update() throws SQLException {
        String query = "UPDATE bookings SET status = ?, payment_status = ?, notes = ?, " +
                      "updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, status, paymentStatus, notes, id) > 0;
    }

    /**
     * Find booking by ID
     */
    public Booking find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToBooking(rs);
            }
        }
        return null;
    }

    /**
     * Get bookings by user
     */
    public List<Booking> getByUser(long userId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (ResultSet rs = findWhere("user_id = ? ORDER BY booking_date DESC", userId)) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        return bookings;
    }

    /**
     * Get bookings by ground
     */
    public List<Booking> getByGround(long groundId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (ResultSet rs = findWhere("ground_id = ? ORDER BY booking_date DESC", groundId)) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        return bookings;
    }

    /**
     * Get bookings by coach
     */
    public List<Booking> getByCoach(long coachId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (ResultSet rs = findWhere("coach_id = ? ORDER BY booking_date DESC", coachId)) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        return bookings;
    }

    /**
     * Check if time slot is available
     */
    public boolean isTimeSlotAvailable(Long groundId, Long coachId, Timestamp date, String timeSlot) throws SQLException {
        String condition;
        Object[] params;

        if (groundId != null) {
            condition = "ground_id = ? AND booking_date = ? AND time_slot = ? AND status NOT IN ('cancelled', 'rejected')";
            params = new Object[]{groundId, date, timeSlot};
        } else {
            condition = "coach_id = ? AND booking_date = ? AND time_slot = ? AND status NOT IN ('cancelled', 'rejected')";
            params = new Object[]{coachId, date, timeSlot};
        }

        return countWhere(condition, params) == 0;
    }

    /**
     * Cancel booking
     */
    public boolean cancel(long id) throws SQLException {
        String query = "UPDATE bookings SET status = 'cancelled', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Confirm booking
     */
    public boolean confirm(long id) throws SQLException {
        String query = "UPDATE bookings SET status = 'confirmed', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Complete booking
     */
    public boolean complete(long id) throws SQLException {
        String query = "UPDATE bookings SET status = 'completed', updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, id) > 0;
    }

    /**
     * Update payment status
     */
    public boolean updatePaymentStatus(long id, String paymentStatus, Long paymentId) throws SQLException {
        String query = "UPDATE bookings SET payment_status = ?, payment_id = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, paymentStatus, paymentId, id) > 0;
    }

    /**
     * Get upcoming bookings
     */
    public List<Booking> getUpcoming(long userId) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE user_id = ? AND booking_date >= NOW() " +
                      "AND status = 'confirmed' ORDER BY booking_date ASC";
        try (ResultSet rs = executeQuery(query, userId)) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        return bookings;
    }

    /**
     * Get booking statistics
     */
    public long countByStatus(String status) throws SQLException {
        return countWhere("status = ?", status);
    }

    /**
     * Map ResultSet to Booking object
     */
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getLong("id"));
        booking.setUserId(rs.getLong("user_id"));
        booking.setGroundId(rs.getObject("ground_id") != null ? rs.getLong("ground_id") : null);
        booking.setCoachId(rs.getObject("coach_id") != null ? rs.getLong("coach_id") : null);
        booking.setBookingType(rs.getString("booking_type"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        booking.setTimeSlot(rs.getString("time_slot"));
        booking.setDuration(rs.getInt("duration"));
        booking.setTotalAmount(rs.getDouble("total_amount"));
        booking.setStatus(rs.getString("status"));
        booking.setPaymentStatus(rs.getString("payment_status"));
        booking.setPaymentId(rs.getObject("payment_id") != null ? rs.getLong("payment_id") : null);
        booking.setNotes(rs.getString("notes"));
        booking.setCreatedAt(rs.getTimestamp("created_at"));
        booking.setUpdatedAt(rs.getTimestamp("updated_at"));
        return booking;
    }
}
