package com.example.kyrsach;

import com.example.kyrsach.controllers.AuthController;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.views.LoginView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        setLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            try {
                Logger.info("Запуск системы инвестирования...");

                LoginView loginView = new LoginView();
                AuthController authController = new AuthController(loginView);
                loginView.setVisible(true);

                Logger.info("Система инвестирования успешно запущена");

            } catch (Exception e) {
                Logger.error("Критическая ошибка при запуске приложения: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Критическая ошибка при запуске приложения: " + e.getMessage() +
                                "\n\nПроверьте:\n1. Запущен ли XAMPP MySQL\n2. Создана ли база данных 'investment_system'\n3. Настройки подключения в DatabaseConnection.java",
                        "Ошибка запуска",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static void setLookAndFeel() {
        try {

            UIManager.put("Button.foreground", new java.awt.Color(0, 0, 0));
            UIManager.put("Panel.background", new java.awt.Color(240, 240, 240));
            UIManager.put("Table.background", new java.awt.Color(255, 255, 255));
            UIManager.put("Table.gridColor", new java.awt.Color(200, 200, 200));

        } catch (Exception e) {
            Logger.warning("Не удалось установить системный Look and Feel: " + e.getMessage());
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ex) {
                Logger.warning("Не удалось установить альтернативный Look and Feel");
            }
        }
    }
}