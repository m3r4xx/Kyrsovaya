package com.example.kyrsach.dao;

import com.example.kyrsach.models.Security;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SecurityDAO {
    private Connection connection;

    public SecurityDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Security> getAllSecurities() {
        List<Security> securities = new ArrayList<>();
        String sql = "SELECT * FROM securities WHERE is_active = TRUE ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                securities.add(extractSecurityFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения списка ценных бумаг: " + e.getMessage());
        }
        return securities;
    }

    public Security getSecurityById(int id) {
        String sql = "SELECT * FROM securities WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractSecurityFromResultSet(rs);
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения ценной бумаги по ID: " + e.getMessage());
        }
        return null;
    }

    public List<Security> getSecuritiesByType(int typeId) {
        List<Security> securities = new ArrayList<>();
        String sql = "SELECT * FROM securities WHERE security_type_id = ? AND is_active = TRUE ORDER BY name";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, typeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                securities.add(extractSecurityFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения ценных бумаг по типу: " + e.getMessage());
        }
        return securities;
    }

    public boolean updateSecurityPrice(int securityId, double newPrice) {
        String sql = "UPDATE securities SET current_price = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, newPrice);
            stmt.setInt(2, securityId);

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Цена ценной бумаги ID " + securityId + " обновлена на " + newPrice);
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка обновления цены ценной бумаги: " + e.getMessage());
        }
        return false;
    }

    private Security extractSecurityFromResultSet(ResultSet rs) throws SQLException {
        Security security = new Security();
        security.setId(rs.getInt("id"));
        security.setName(rs.getString("name"));
        security.setTicker(rs.getString("ticker"));
        security.setSecurityTypeId(rs.getInt("security_type_id"));
        security.setIssuer(rs.getString("issuer"));
        security.setCurrentPrice(rs.getDouble("current_price"));
        security.setCurrency(rs.getString("currency"));
        security.setDividendYield(rs.getDouble("dividend_yield"));
        if (rs.wasNull()) security.setDividendYield(null);

        security.setMaturityDate(rs.getString("maturity_date"));
        security.setCouponRate(rs.getDouble("coupon_rate"));
        if (rs.wasNull()) security.setCouponRate(null);

        security.setActive(rs.getBoolean("is_active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            security.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            security.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return security;
    }
}