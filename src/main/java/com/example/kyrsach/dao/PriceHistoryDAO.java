package com.example.kyrsach.dao;

import com.example.kyrsach.models.PriceHistory;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PriceHistoryDAO {
    private Connection connection;

    public PriceHistoryDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<PriceHistory> getPriceHistoryBySecurity(int securityId) {
        List<PriceHistory> history = new ArrayList<>();
        String sql = "SELECT * FROM price_history WHERE security_id = ? ORDER BY date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, securityId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                history.add(extractPriceHistoryFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения истории цен: " + e.getMessage());
        }
        return history;
    }

    public boolean addPriceHistory(PriceHistory priceHistory) {
        String sql = "INSERT INTO price_history (security_id, price, date, volume, change_percent) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, priceHistory.getSecurityId());
            stmt.setDouble(2, priceHistory.getPrice());
            stmt.setDate(3, Date.valueOf(priceHistory.getDate()));
            stmt.setObject(4, priceHistory.getVolume());
            stmt.setObject(5, priceHistory.getChangePercent());

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("История цены для ценной бумаги ID " + priceHistory.getSecurityId() + " добавлена");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка добавления истории цен: " + e.getMessage());
        }
        return false;
    }

    public PriceHistory getLatestPrice(int securityId) {
        String sql = "SELECT * FROM price_history WHERE security_id = ? ORDER BY date DESC LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, securityId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractPriceHistoryFromResultSet(rs);
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения последней цены: " + e.getMessage());
        }
        return null;
    }

    private PriceHistory extractPriceHistoryFromResultSet(ResultSet rs) throws SQLException {
        PriceHistory history = new PriceHistory();
        history.setId(rs.getInt("id"));
        history.setSecurityId(rs.getInt("security_id"));
        history.setPrice(rs.getDouble("price"));

        Date date = rs.getDate("date");
        if (date != null) {
            history.setDate(date.toLocalDate());
        }

        history.setVolume(rs.getLong("volume"));
        if (rs.wasNull()) history.setVolume(null);

        history.setChangePercent(rs.getDouble("change_percent"));
        if (rs.wasNull()) history.setChangePercent(null);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            history.setCreatedAt(createdAt.toLocalDateTime());
        }

        return history;
    }
}