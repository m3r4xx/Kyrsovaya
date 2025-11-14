package com.example.kyrsach.dao;

import com.example.kyrsach.models.SecurityType;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SecurityTypeDAO {
    private Connection connection;

    public SecurityTypeDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<SecurityType> getAllSecurityTypes() {
        List<SecurityType> types = new ArrayList<>();
        String sql = "SELECT * FROM security_types ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                types.add(extractSecurityTypeFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения типов ценных бумаг: " + e.getMessage());
        }
        return types;
    }

    public SecurityType getSecurityTypeById(int id) {
        String sql = "SELECT * FROM security_types WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractSecurityTypeFromResultSet(rs);
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения типа ценной бумаги по ID: " + e.getMessage());
        }
        return null;
    }

    private SecurityType extractSecurityTypeFromResultSet(ResultSet rs) throws SQLException {
        SecurityType type = new SecurityType();
        type.setId(rs.getInt("id"));
        type.setName(rs.getString("name"));
        type.setDescription(rs.getString("description"));
        type.setRiskLevel(rs.getString("risk_level"));
        return type;
    }
}