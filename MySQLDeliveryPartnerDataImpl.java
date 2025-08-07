package com.foodorder.common.data;

import com.foodorder.common.models.DeliveryPartner;
import com.foodorder.utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLDeliveryPartnerDataImpl implements DeliveryPartnerData {

    public MySQLDeliveryPartnerDataImpl() {}

    @Override
    public void addDeliveryPartner(DeliveryPartner partner) {
        String sql = "INSERT INTO delivery_partners (name, total_deliveries, rating) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, partner.getName());
            ps.setInt(2, partner.getTotalDeliveries());
            ps.setDouble(3, partner.getRating());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Adding delivery partner failed, no rows affected.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while adding delivery partner", e);
        }
    }

    @Override
    public void updateDeliveryPartner(DeliveryPartner partner) {
        String sql = "UPDATE delivery_partners SET name = ?, total_deliveries = ?, rating = ? WHERE partner_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, partner.getName());
            ps.setInt(2, partner.getTotalDeliveries());
            ps.setDouble(3, partner.getRating());
            ps.setInt(4, partner.getPartnerId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No delivery partner found with id " + partner.getPartnerId());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while updating delivery partner", e);
        }
    }

    @Override
    public void deleteDeliveryPartner(int partnerId) {
        String sql = "DELETE FROM delivery_partners WHERE partner_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, partnerId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No delivery partner found with id " + partnerId);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while deleting delivery partner", e);
        }
    }

    @Override
    public DeliveryPartner getDeliveryPartnerById(int partnerId) {
        String sql = "SELECT partner_id, name, total_deliveries, rating FROM delivery_partners WHERE partner_id = ?";
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, partnerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPartnerFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching delivery partner by id", e);
        }
        return null;
    }

    @Override
    public List<DeliveryPartner> getAllDeliveryPartners() {
        String sql = "SELECT partner_id, name, total_deliveries, rating FROM delivery_partners";
        List<DeliveryPartner> partners = new ArrayList<>();
        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                partners.add(extractPartnerFromResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error while fetching all delivery partners", e);
        }
        return partners;
    }

    private DeliveryPartner extractPartnerFromResultSet(ResultSet rs) throws SQLException {
        DeliveryPartner partner = new DeliveryPartner();
        partner.setPartnerId(rs.getInt("partner_id"));
        partner.setName(rs.getString("name"));
        partner.setTotalDeliveries(rs.getInt("total_deliveries"));
        partner.setRating(rs.getDouble("rating"));
        return partner;
    }
}
