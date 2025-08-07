package com.foodorder.common.data;

import com.foodorder.common.models.Product;
import com.foodorder.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLProductDataImpl implements ProductData {

    public MySQLProductDataImpl() {
    }

    @Override
    public void addProduct(Product product) {
        String sql = "INSERT INTO products (name, price, category, is_deleted) VALUES (?, ?, ?, false)";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setString(3, product.getCategory());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Adding product failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while adding product", e);
        }
    }

    @Override
    public void updatePrice(int productId, double newPrice) {
        String sql = "UPDATE products SET price = ? WHERE product_id = ? AND is_deleted = false";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDouble(1, newPrice);
            ps.setInt(2, productId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No product found to update price for product_id " + productId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while updating product price", e);
        }
    }

    @Override
    public void deleteProduct(int productId) {
        // soft delete: set is_deleted to true
        String sql = "UPDATE products SET is_deleted = true WHERE product_id = ? AND is_deleted = false";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No product found to delete with product_id " + productId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while deleting product", e);
        }
    }

    @Override
    public Product getProductById(int productId) {
        String sql = "SELECT product_id, name, price, category, is_deleted FROM products WHERE product_id = ? AND is_deleted = false";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractProductFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching product by id", e);
        }
        return null;
    }

    @Override
    public List<Product> getAllProducts() {
        String sql = "SELECT product_id, name, price, category, is_deleted FROM products WHERE is_deleted = false";
        List<Product> products = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(extractProductFromResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching all products", e);
        }
        return products;
    }

    private Product extractProductFromResultSet(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getDouble("price"));
        p.setCategory(rs.getString("category"));
        p.setDeleted(rs.getBoolean("is_deleted"));
        return p;
    }
}
