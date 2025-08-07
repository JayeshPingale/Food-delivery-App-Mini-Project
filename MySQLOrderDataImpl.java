package com.foodorder.common.data;

import com.foodorder.common.models.Order;
import com.foodorder.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLOrderDataImpl implements OrderData {

	private Connection connection = null;
	@Override
    public int placeOrder(Order order) {
    	try {
			this.connection = DBConnection.getInstance().getConnection();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        if (order == null) throw new IllegalArgumentException("Order cannot be null.");
        String sql = "INSERT INTO orders (user_id, total_amount, discount_applied, payment_mode, delivery_partner_id, order_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getUserId());
            ps.setDouble(2, order.getTotalAmount());
            ps.setDouble(3, order.getDiscountApplied());
            ps.setString(4, order.getPaymentMode());
            ps.setInt(5, order.getDeliveryPartnerId());
            ps.setString(6, order.getOrderStatus());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // return new order_id
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while placing order", e);
        }
        return -1; // failure
    }

    @Override
    public List<Order> getOrderHistory(int userId) {
        List<Order> orderList = new ArrayList<>();
        if (userId <= 0) return orderList;
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orderList.add(new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("discount_applied"),
                        rs.getString("payment_mode"),
                        rs.getInt("delivery_partner_id"),
                        rs.getString("order_status")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching order history", e);
        }
        return orderList;
    }

    @Override
    public Order getOrderById(int orderId) {
        if (orderId <= 0) return null;
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getDouble("discount_applied"),
                        rs.getString("payment_mode"),
                        rs.getInt("delivery_partner_id"),
                        rs.getString("order_status")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching order by id", e);
        }
        return null;
    }
}
