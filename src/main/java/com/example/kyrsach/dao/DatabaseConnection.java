package com.example.kyrsach.dao;

import com.example.kyrsach.utils.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String URL = "jdbc:mysql://localhost:3306/investment_system?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            Logger.info("Успешное подключение к базе данных");
        } catch (ClassNotFoundException e) {
            Logger.error("Не найден драйвер MySQL: " + e.getMessage());
        } catch (SQLException e) {
            Logger.error("Ошибка подключения к базе данных: " + e.getMessage());
            Logger.error("Проверьте:\n1. Запущен ли XAMPP MySQL\n2. Создана ли база 'investment_system'\n3. Правильность логина/пароля");
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            Logger.error("Ошибка проверки соединения: " + e.getMessage());
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                Logger.info("Соединение с базой данных закрыто");
            }
        } catch (SQLException e) {
            Logger.error("Ошибка закрытия соединения: " + e.getMessage());
        }
    }
}