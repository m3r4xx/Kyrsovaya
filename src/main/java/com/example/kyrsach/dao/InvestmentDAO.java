package com.example.kyrsach.dao;

import com.example.kyrsach.models.Investment;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvestmentDAO {
    private Connection connection;

    public InvestmentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Investment> getAllInvestments() {
        List<Investment> investments = new ArrayList<>();
        String sql = "SELECT * FROM investments ORDER BY investment_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                investments.add(extractInvestmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения списка инвестиций: " + e.getMessage());
        }
        return investments;
    }

    public List<Investment> getInvestmentsByClient(int clientId) {
        List<Investment> investments = new ArrayList<>();
        String sql = "SELECT * FROM investments WHERE client_id = ? ORDER BY investment_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                investments.add(extractInvestmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения инвестиций клиента: " + e.getMessage());
        }
        return investments;
    }

    public List<Investment> getActiveInvestments() {
        List<Investment> investments = new ArrayList<>();
        String sql = "SELECT * FROM investments WHERE status = 'АКТИВНА' ORDER BY investment_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                investments.add(extractInvestmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения активных инвестиций: " + e.getMessage());
        }
        return investments;
    }

    public boolean addInvestment(Investment investment) {
        String sql = "INSERT INTO investments (client_id, security_id, amount, quantity, purchase_price, investment_date, term_months, expected_profit, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, investment.getClientId());
            stmt.setInt(2, investment.getSecurityId());
            stmt.setDouble(3, investment.getAmount());
            stmt.setDouble(4, investment.getQuantity());
            stmt.setDouble(5, investment.getPurchasePrice());
            stmt.setDate(6, Date.valueOf(investment.getInvestmentDate()));
            stmt.setObject(7, investment.getTermMonths());
            stmt.setDouble(8, investment.getExpectedProfit());
            stmt.setString(9, investment.getStatus() != null ? investment.getStatus() : "АКТИВНА");

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Инвестиция для клиента ID " + investment.getClientId() + " успешно добавлена");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка добавления инвестиции: " + e.getMessage());
        }
        return false;
    }

    public boolean updateInvestmentProfit(int investmentId, double actualProfit) {
        String sql = "UPDATE investments SET actual_profit = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, actualProfit);
            stmt.setInt(2, investmentId);

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Прибыль инвестиции ID " + investmentId + " обновлена на " + actualProfit);
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка обновления прибыли инвестиции: " + e.getMessage());
        }
        return false;
    }

    public boolean closeInvestment(int investmentId) {
        String sql = "UPDATE investments SET status = 'ЗАКРЫТА' WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, investmentId);

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Инвестиция ID " + investmentId + " закрыта");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка закрытия инвестиции: " + e.getMessage());
        }
        return false;
    }

    private Investment extractInvestmentFromResultSet(ResultSet rs) throws SQLException {
        Investment investment = new Investment();
        investment.setId(rs.getInt("id"));
        investment.setClientId(rs.getInt("client_id"));
        investment.setSecurityId(rs.getInt("security_id"));
        investment.setAmount(rs.getDouble("amount"));
        investment.setQuantity(rs.getDouble("quantity"));
        investment.setPurchasePrice(rs.getDouble("purchase_price"));

        Date investmentDate = rs.getDate("investment_date");
        if (investmentDate != null) {
            investment.setInvestmentDate(investmentDate.toLocalDate());
        }

        investment.setTermMonths(rs.getInt("term_months"));
        if (rs.wasNull()) investment.setTermMonths(null);

        investment.setExpectedProfit(rs.getDouble("expected_profit"));
        investment.setActualProfit(rs.getDouble("actual_profit"));
        investment.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            investment.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            investment.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return investment;
    }
}