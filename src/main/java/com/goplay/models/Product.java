package com.goplay.models;

import com.goplay.core.BaseModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Product Model
 * Represents products in the e-commerce system
 */
public class Product extends BaseModel {
    private Long id;
    private Long shopId;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private String category;
    private String images;
    private Double rating;
    private Integer totalReviews;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "products";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getShopId() { return shopId; }
    public void setShopId(Long shopId) { this.shopId = shopId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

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
     * Create a new product
     */
    public long create() throws SQLException {
        String query = "INSERT INTO products (shop_id, name, description, price, stock, category, " +
                      "images, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        return executeInsert(query, shopId, name, description, price, stock, category, images, status);
    }

    /**
     * Update product
     */
    public boolean update() throws SQLException {
        String query = "UPDATE products SET name = ?, description = ?, price = ?, stock = ?, " +
                      "category = ?, images = ?, status = ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, name, description, price, stock, category, images, status, id) > 0;
    }

    /**
     * Find product by ID
     */
    public Product find(long id) throws SQLException {
        try (ResultSet rs = findById(id)) {
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        }
        return null;
    }

    /**
     * Get all products
     */
    public List<Product> getAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = findWhere("status = ?", "active")) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Get products by shop
     */
    public List<Product> getByShop(long shopId) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = findWhere("shop_id = ?", shopId)) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Get products by category
     */
    public List<Product> getByCategory(String category) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = findWhere("category = ? AND status = ?", category, "active")) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Search products
     */
    public List<Product> search(String searchTerm, String category, Double minPrice, Double maxPrice) throws SQLException {
        List<Product> products = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM products WHERE status = 'active'");
        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            query.append(" AND (name LIKE ? OR description LIKE ?)");
            String pattern = "%" + searchTerm + "%";
            params.add(pattern);
            params.add(pattern);
        }

        if (category != null && !category.isEmpty()) {
            query.append(" AND category = ?");
            params.add(category);
        }

        if (minPrice != null) {
            query.append(" AND price >= ?");
            params.add(minPrice);
        }

        if (maxPrice != null) {
            query.append(" AND price <= ?");
            params.add(maxPrice);
        }

        query.append(" ORDER BY created_at DESC");

        try (ResultSet rs = executeQuery(query.toString(), params.toArray())) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Update stock
     */
    public boolean updateStock(long productId, int quantity) throws SQLException {
        String query = "UPDATE products SET stock = stock + ?, updated_at = NOW() WHERE id = ?";
        return executeUpdate(query, quantity, productId) > 0;
    }

    /**
     * Decrease stock (for orders)
     */
    public boolean decreaseStock(long productId, int quantity) throws SQLException {
        String query = "UPDATE products SET stock = stock - ?, updated_at = NOW() WHERE id = ? AND stock >= ?";
        return executeUpdate(query, quantity, productId, quantity) > 0;
    }

    /**
     * Check if product is in stock
     */
    public boolean isInStock(long productId, int quantity) throws SQLException {
        try (ResultSet rs = findWhere("id = ? AND stock >= ?", productId, quantity)) {
            return rs.next();
        }
    }

    /**
     * Get top selling products
     */
    public List<Product> getTopSelling(int limit) throws SQLException {
        List<Product> products = new ArrayList<>();
        String query = "SELECT p.*, COUNT(oi.id) as order_count FROM products p " +
                      "LEFT JOIN order_items oi ON p.id = oi.product_id " +
                      "WHERE p.status = 'active' " +
                      "GROUP BY p.id ORDER BY order_count DESC LIMIT ?";
        try (ResultSet rs = executeQuery(query, limit)) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setShopId(rs.getLong("shop_id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setStock(rs.getInt("stock"));
        product.setCategory(rs.getString("category"));
        product.setImages(rs.getString("images"));
        product.setRating(rs.getDouble("rating"));
        product.setTotalReviews(rs.getInt("total_reviews"));
        product.setStatus(rs.getString("status"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        return product;
    }
}
