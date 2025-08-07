package com.foodorder.common.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.foodorder.common.models.Discount;
import com.foodorder.utils.DBConnection;

public class MySQLDiscountDataImpl implements DiscountData {

    public MySQLDiscountDataImpl() {
        // Constructor me connection ka instance variable rakhna zaroori nahi
        // Connection har method me local banayenge
    }

    @Override
    public void addDiscount(Discount discount) {
        String sql = "INSERT INTO discounts (coupon_code, discount_percentage, max_discount_amount, minimum_order_amount, usage_limit, times_used) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, discount.getCouponCode());
            ps.setDouble(2, discount.getDiscountPercentage());

            if (discount.getMaxDiscountAmount() != null) {
                ps.setDouble(3, discount.getMaxDiscountAmount());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }

            ps.setDouble(4, discount.getMinimumOrderAmount());

            if (discount.getUsageLimit() != null) {
                ps.setInt(5, discount.getUsageLimit());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.setInt(6, discount.getTimesUsed());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Adding discount failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while adding discount", e);
        }
    }

    @Override
    public void updateDiscount(Discount discount) {
        String sql = "UPDATE discounts SET coupon_code = ?, discount_percentage = ?, max_discount_amount = ?, minimum_order_amount = ?, usage_limit = ?, times_used = ? WHERE discount_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, discount.getCouponCode());
            ps.setDouble(2, discount.getDiscountPercentage());

            if (discount.getMaxDiscountAmount() != null) {
                ps.setDouble(3, discount.getMaxDiscountAmount());
            } else {
                ps.setNull(3, Types.DOUBLE);
            }

            ps.setDouble(4, discount.getMinimumOrderAmount());

            if (discount.getUsageLimit() != null) {
                ps.setInt(5, discount.getUsageLimit());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.setInt(6, discount.getTimesUsed());

            ps.setInt(7, discount.getDiscountId());

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No discount found to update with id " + discount.getDiscountId());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while updating discount", e);
        }
    }

    @Override
    public void deleteDiscount(int discountId) {
        String sql = "DELETE FROM discounts WHERE discount_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, discountId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No discount found to delete with id " + discountId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while deleting discount", e);
        }
    }

    @Override
    public Discount getDiscountByCoupon(String couponCode) {
        String sql = "SELECT * FROM discounts WHERE coupon_code = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, couponCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractDiscountFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching discount by coupon", e);
        }
        return null;
    }

    @Override
    public Discount getDiscountById(int discountId) {
        String sql = "SELECT * FROM discounts WHERE discount_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, discountId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractDiscountFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching discount by id", e);
        }
        return null;
    }

    @Override
    public List<Discount> getAllDiscounts() {
        String sql = "SELECT * FROM discounts";
        List<Discount> discounts = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                discounts.add(extractDiscountFromResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching all discounts", e);
        }
        return discounts;
    }

    private Discount extractDiscountFromResultSet(ResultSet rs) throws SQLException {
        Discount d = new Discount();

        d.setDiscountId(rs.getInt("discount_id"));
        d.setCouponCode(rs.getString("coupon_code"));
        d.setDiscountPercentage(rs.getDouble("discount_percentage"));

        double maxDisc = rs.getDouble("max_discount_amount");
        if (rs.wasNull()) {
            d.setMaxDiscountAmount(null);
        } else {
            d.setMaxDiscountAmount(maxDisc);
        }

        d.setMinimumOrderAmount(rs.getDouble("minimum_order_amount"));

        int usageLimit = rs.getInt("usage_limit");
        if (rs.wasNull()) {
            d.setUsageLimit(null);
        } else {
            d.setUsageLimit(usageLimit);
        }

        d.setTimesUsed(rs.getInt("times_used"));

        return d;
    }
}
