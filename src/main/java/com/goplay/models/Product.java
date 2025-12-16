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
    private String name;
    private String sku;
    private String description;
    private Integer categoryId;
    private String brand;
    private Double price;
    private Double comparePrice;
    private Double costPrice;
    private Integer stockQuantity;
    private Integer minStockLevel;
    private Double weight;
    private String dimensions;
    private String specifications;
    private String features;
    private String images;
    private String tags;
    private String status;
    private Double rating;
    private Integer totalReviews;
    private Integer totalSales;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    @Override
    protected String getTableName() {
        return "products";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Double getComparePrice() { return comparePrice; }
    public void setComparePrice(Double comparePrice) { this.comparePrice = comparePrice; }

    public Double getCostPrice() { return costPrice; }
    public void setCostPrice(Double costPrice) { this.costPrice = costPrice; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Integer getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public String getSpecifications() { return specifications; }
    public void setSpecifications(String specifications) { this.specifications = specifications; }

    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }

    public Integer getTotalSales() { return totalSales; }
    public void setTotalSales(Integer totalSales) { this.totalSales = totalSales; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Create a new product
     */
    public long create() throws SQLException {
        String query = "INSERT INTO products (name, sku, description, category_id, brand, price, " +
                      "compare_price, cost_price, stock_quantity, min_stock_level, weight, dimensions, " +
                      "specifications, features, images, tags, status) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeInsert(query, name, sku, description, categoryId, brand, price, comparePrice, costPrice,
                           stockQuantity, minStockLevel, weight, dimensions, specifications, features, images, tags, status);
    }

    /**
     * Update product
     */
    public boolean update() throws SQLException {
        String query = "UPDATE products SET name = ?, sku = ?, description = ?, category_id = ?, brand = ?, " +
                      "price = ?, compare_price = ?, cost_price = ?, stock_quantity = ?, min_stock_level = ?, " +
                      "weight = ?, dimensions = ?, specifications = ?, features = ?, images = ?, tags = ?, status = ? WHERE id = ?";
        return executeUpdate(query, name, sku, description, categoryId, brand, price, comparePrice, costPrice,
                           stockQuantity, minStockLevel, weight, dimensions, specifications, features, images, tags, status, id) > 0;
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
     * Get products by category
     */
    public List<Product> getByCategory(int categoryId) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = findWhere("category_id = ? AND status = ?", categoryId, "active")) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Get products by brand
     */
    public List<Product> getByBrand(String brand) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = findWhere("brand = ? AND status = ?", brand, "active")) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Search products
     */
    public List<Product> search(String searchTerm, Integer categoryId, Double minPrice, Double maxPrice) throws SQLException {
        List<Product> products = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM products WHERE status = 'active'");
        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            query.append(" AND (name LIKE ? OR description LIKE ? OR brand LIKE ?)");
            String pattern = "%" + searchTerm + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (categoryId != null) {
            query.append(" AND category_id = ?");
            params.add(categoryId);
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
        String query = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE id = ?";
        return executeUpdate(query, quantity, productId) > 0;
    }

    /**
     * Decrease stock (for orders)
     */
    public boolean decreaseStock(long productId, int quantity) throws SQLException {
        String query = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?";
        return executeUpdate(query, quantity, productId, quantity) > 0;
    }

    /**
     * Check if product is in stock
     */
    public boolean isInStock(long productId, int quantity) throws SQLException {
        try (ResultSet rs = findWhere("id = ? AND stock_quantity >= ?", productId, quantity)) {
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
        product.setName(rs.getString("name"));
        product.setSku(rs.getString("sku"));
        product.setDescription(rs.getString("description"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setBrand(rs.getString("brand"));
        product.setPrice(rs.getDouble("price"));
        product.setComparePrice(rs.getObject("compare_price") != null ? rs.getDouble("compare_price") : null);
        product.setCostPrice(rs.getObject("cost_price") != null ? rs.getDouble("cost_price") : null);
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setMinStockLevel(rs.getInt("min_stock_level"));
        product.setWeight(rs.getObject("weight") != null ? rs.getDouble("weight") : null);
        product.setDimensions(rs.getString("dimensions"));
        product.setSpecifications(rs.getString("specifications"));
        product.setFeatures(rs.getString("features"));
        product.setImages(rs.getString("images"));
        product.setTags(rs.getString("tags"));
        product.setStatus(rs.getString("status"));
        product.setRating(rs.getDouble("rating"));
        product.setTotalReviews(rs.getInt("total_reviews"));
        product.setTotalSales(rs.getInt("total_sales"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        return product;
    }
}
