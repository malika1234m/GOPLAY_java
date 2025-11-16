package com.goplay.models;

import com.goplay.core.BaseModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Payment Model
 * Represents payments in the system
 */
public class Payment extends BaseModel {
    private Long id;
    private Long userId;
    private Long bookingId;
    private Long orderId;
    private Double amount;
    private String paymentMethod;
    private String transactionId;
    private String status;
    private String currency;
    private Timestamp paymentDate;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "payments";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new payment
     */
    public long create() throws SQLException {
        String query = "INSERT INTO payments (user_id, booking_id, order_id, amount, payment_method, " +
                      "transaction_id, status, currency, payment_date, created_at, updated_at) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, userId, bookingId, orderId, amount, paymentMethod,
                           transactionId, status, currency, paymentDate);
    }

    /**
     * Update payment status
     */
    public boolean updateStatus(long id, String status, String transactionId) throws SQLException {
        String query = "UPDATE payments SET status = ?, transaction_id = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, status, transactionId, id) > 0;
    }

    /**
     * Find payment by ID
     */
    public Payment find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        }
        return null;
    }

    /**
     * Find payment by transaction ID
     */
    public Payment findByTransactionId(String transactionId) throws SQLException {
        try (ResultSet rs = findWhere("transaction_id = ?", transactionId)) {
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        }
        return null;
    }

    /**
     * Get payments by user
     */
    public List<Payment> getByUser(long userId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        try (ResultSet rs = findWhere("user_id = ? ORDER BY created_at DESC", userId)) {
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }
        return payments;
    }

    /**
     * Get payment by booking
     */
    public Payment getByBooking(long bookingId) throws SQLException {
        try (ResultSet rs = findWhere("booking_id = ?", bookingId)) {
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        }
        return null;
    }

    /**
     * Get payment by order
     */
    public Payment getByOrder(long orderId) throws SQLException {
        try (ResultSet rs = findWhere("order_id = ?", orderId)) {
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        }
        return null;
    }

    /**
     * Get total revenue
     */
    public double getTotalRevenue() throws SQLException {
        String query = "SELECT SUM(amount) FROM payments WHERE status = 'completed'";
        try (ResultSet rs = executeQuery(query)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    /**
     * Get revenue by date range
     */
    public double getRevenueByDateRange(Timestamp startDate, Timestamp endDate) throws SQLException {
        String query = "SELECT SUM(amount) FROM payments WHERE status = 'completed' " +
                      "AND payment_date BETWEEN ? AND ?";
        try (ResultSet rs = executeQuery(query, startDate, endDate)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    /**
     * Map ResultSet to Payment object
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getLong("id"));
        payment.setUserId(rs.getLong("user_id"));
        payment.setBookingId(rs.getObject("booking_id") != null ? rs.getLong("booking_id") : null);
        payment.setOrderId(rs.getObject("order_id") != null ? rs.getLong("order_id") : null);
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setStatus(rs.getString("status"));
        payment.setCurrency(rs.getString("currency"));
        payment.setPaymentDate(rs.getTimestamp("payment_date"));
        payment.setCreatedAt(rs.getTimestamp("created_at"));
        payment.setUpdatedAt(rs.getTimestamp("updated_at"));
        return payment;
    }
}
