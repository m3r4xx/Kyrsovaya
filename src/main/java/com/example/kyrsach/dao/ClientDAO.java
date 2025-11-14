package com.example.kyrsach.dao;

import com.example.kyrsach.models.Client;
import com.example.kyrsach.utils.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private Connection connection;

    public ClientDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY name";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(extractClientFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения списка клиентов: " + e.getMessage());
        }
        return clients;
    }

    public Client getClientById(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractClientFromResultSet(rs);
            }
        } catch (SQLException e) {
            Logger.error("Ошибка получения клиента по ID: " + e.getMessage());
        }
        return null;
    }

    public boolean addClient(Client client) {
        String sql = "INSERT INTO clients (name, ownership_type, address, phone, contact_person, email, registration_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getOwnershipType());
            stmt.setString(3, client.getAddress());
            stmt.setString(4, client.getPhone());
            stmt.setString(5, client.getContactPerson());
            stmt.setString(6, client.getEmail());
            stmt.setString(7, client.getRegistrationDate());

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Клиент " + client.getName() + " успешно добавлен");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка добавления клиента: " + e.getMessage());
        }
        return false;
    }

    public boolean updateClient(Client client) {
        String sql = "UPDATE clients SET name = ?, ownership_type = ?, address = ?, phone = ?, contact_person = ?, email = ?, registration_date = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getOwnershipType());
            stmt.setString(3, client.getAddress());
            stmt.setString(4, client.getPhone());
            stmt.setString(5, client.getContactPerson());
            stmt.setString(6, client.getEmail());
            stmt.setString(7, client.getRegistrationDate());
            stmt.setInt(8, client.getId());

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Клиент " + client.getName() + " успешно обновлен");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка обновления клиента: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteClient(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int result = stmt.executeUpdate();
            if (result > 0) {
                Logger.info("Клиент с ID " + id + " успешно удален");
                return true;
            }
        } catch (SQLException e) {
            Logger.error("Ошибка удаления клиента: " + e.getMessage());
        }
        return false;
    }

    public List<Client> searchClients(String searchTerm) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE name LIKE ? OR contact_person LIKE ? OR phone LIKE ? ORDER BY name";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                clients.add(extractClientFromResultSet(rs));
            }
        } catch (SQLException e) {
            Logger.error("Ошибка поиска клиентов: " + e.getMessage());
        }
        return clients;
    }

    private Client extractClientFromResultSet(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setName(rs.getString("name"));
        client.setOwnershipType(rs.getString("ownership_type"));
        client.setAddress(rs.getString("address"));
        client.setPhone(rs.getString("phone"));
        client.setContactPerson(rs.getString("contact_person"));
        client.setEmail(rs.getString("email"));
        client.setRegistrationDate(rs.getString("registration_date"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            client.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            client.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return client;
    }
}