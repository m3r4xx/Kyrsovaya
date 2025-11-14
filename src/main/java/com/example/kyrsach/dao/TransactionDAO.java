package com.example.kyrsach.dao;

import com.example.kyrsach.models.Transaction;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private Connection connection;

    public TransactionDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Transaction> getTransactionsByInvestment(int investmentId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE investment_id = ? ORDER BY transaction_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, investmentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения транзакций: " + e.getMessage());
        }
        return transactions;
    }

    public boolean addTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (investment_id, transaction_type, amount, transaction_date, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, transaction.getInvestmentId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setDate(4, Date.valueOf(transaction.getTransactionDate()));
            stmt.setString(5, transaction.getDescription());

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Транзакция для инвестиции ID " + transaction.getInvestmentId() + " добавлена");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка добавления транзакции: " + e.getMessage());
        }
        return false;
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE transaction_date BETWEEN ? AND ? ORDER BY transaction_date DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения транзакций по диапазону дат: " + e.getMessage());
        }
        return transactions;
    }

    private Transaction extractTransactionFromResultSet(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getInt("id"));
        transaction.setInvestmentId(rs.getInt("investment_id"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getDouble("amount"));

        Date transactionDate = rs.getDate("transaction_date");
        if (transactionDate != null) {
            transaction.setTransactionDate(transactionDate.toLocalDate());
        }

        transaction.setDescription(rs.getString("description"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            transaction.setCreatedAt(createdAt.toLocalDateTime());
        }

        return transaction;
    }
}