package com.goplay.core;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Base Model class providing common database operations
 * All model classes should extend this class
 */
public abstract class BaseModel {
    protected Database db;

    public BaseModel() {
        this.db = Database.getInstance();
    }

    /**
     * Get table name - must be implemented by child classes
     */
    protected abstract String getTableName();

    /**
     * Find all records
     */
    protected ResultSet findAll() throws SQLException {
        String query = "SELECT * FROM " + getTableName();
        return db.executeQuery(query);
    }

    /**
     * Find record by ID
     */
    protected ResultSet findById(long id) throws SQLException {
        String query = "SELECT * FROM " + getTableName() + " WHERE id = ?";
        return db.executeQuery(query, id);
    }

    /**
     * Find records by condition
     */
    protected ResultSet findWhere(String condition, Object... params) throws SQLException {
        String query = "SELECT * FROM " + getTableName() + " WHERE " + condition;
        return db.executeQuery(query, params);
    }

    /**
     * Count records
     */
    protected long count() throws SQLException {
        String query = "SELECT COUNT(*) FROM " + getTableName();
        try (ResultSet rs = db.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    /**
     * Count records with condition
     */
    protected long countWhere(String condition, Object... params) throws SQLException {
        String query = "SELECT COUNT(*) FROM " + getTableName() + " WHERE " + condition;
        try (ResultSet rs = db.executeQuery(query, params)) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    /**
     * Delete record by ID
     */
    protected boolean delete(long id) throws SQLException {
        String query = "DELETE FROM " + getTableName() + " WHERE id = ?";
        return db.executeUpdate(query, id) > 0;
    }

    /**
     * Delete records by condition
     */
    protected int deleteWhere(String condition, Object... params) throws SQLException {
        String query = "DELETE FROM " + getTableName() + " WHERE " + condition;
        return db.executeUpdate(query, params);
    }

    /**
     * Check if record exists
     */
    protected boolean exists(long id) throws SQLException {
        String query = "SELECT COUNT(*) FROM " + getTableName() + " WHERE id = ?";
        try (ResultSet rs = db.executeQuery(query, id)) {
            if (rs.next()) {
                return rs.getLong(1) > 0;
            }
        }
        return false;
    }

    /**
     * Execute custom query
     */
    protected ResultSet executeQuery(String query, Object... params) throws SQLException {
        return db.executeQuery(query, params);
    }

    /**
     * Execute custom update
     */
    protected int executeUpdate(String query, Object... params) throws SQLException {
        return db.executeUpdate(query, params);
    }

    /**
     * Execute insert and return generated ID
     */
    protected long executeInsert(String query, Object... params) throws SQLException {
        return db.executeInsert(query, params);
    }

    /**
     * Build WHERE clause from conditions
     */
    protected String buildWhereClause(String... conditions) {
        if (conditions == null || conditions.length == 0) {
            return "";
        }
        return " WHERE " + String.join(" AND ", conditions);
    }

    /**
     * Build ORDER BY clause
     */
    protected String buildOrderBy(String column, String direction) {
        return " ORDER BY " + column + " " + direction;
    }

    /**
     * Build LIMIT clause
     */
    protected String buildLimit(int limit, int offset) {
        return " LIMIT " + limit + " OFFSET " + offset;
    }
}
