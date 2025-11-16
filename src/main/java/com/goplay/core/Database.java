package com.goplay.core;

import java.sql.*;
import java.util.Properties;
import java.io.IOException;
import java.io.InputStream;

/**
 * Database connection management class
 * Handles MySQL database connections using connection pooling
 */
public class Database {
    private static Database instance;
    private Connection connection;
    private String url;
    private String username;
    private String password;

    private Database() {
        try {
            loadDatabaseProperties();
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    private void loadDatabaseProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                // Default configuration
                this.url = "jdbc:mysql://localhost:3306/goplay?useSSL=false&serverTimezone=UTC";
                this.username = "root";
                this.password = "";
                return;
            }
            props.load(input);
            this.url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/goplay?useSSL=false&serverTimezone=UTC");
            this.username = props.getProperty("db.username", "root");
            this.password = props.getProperty("db.password", "");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database properties", e);
        }
    }

    public static Database getInstance() {
        if (instance == null) {
            synchronized (Database.class) {
                if (instance == null) {
                    instance = new Database();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Execute a SELECT query and return ResultSet
     */
    public ResultSet executeQuery(String query, Object... params) throws SQLException {
        PreparedStatement stmt = prepareStatement(query, params);
        return stmt.executeQuery();
    }

    /**
     * Execute INSERT, UPDATE, DELETE queries
     */
    public int executeUpdate(String query, Object... params) throws SQLException {
        try (PreparedStatement stmt = prepareStatement(query, params)) {
            return stmt.executeUpdate();
        }
    }

    /**
     * Execute INSERT and return generated keys
     */
    public long executeInsert(String query, Object... params) throws SQLException {
        try (PreparedStatement stmt = getConnection().prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            setParameters(stmt, params);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return -1;
    }

    /**
     * Prepare a statement with parameters
     */
    private PreparedStatement prepareStatement(String query, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(query);
        setParameters(stmt, params);
        return stmt;
    }

    /**
     * Set parameters for PreparedStatement
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }

    /**
     * Begin transaction
     */
    public void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }

    /**
     * Commit transaction
     */
    public void commit() throws SQLException {
        getConnection().commit();
        getConnection().setAutoCommit(true);
    }

    /**
     * Rollback transaction
     */
    public void rollback() throws SQLException {
        getConnection().rollback();
        getConnection().setAutoCommit(true);
    }
}
