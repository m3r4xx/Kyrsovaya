package com.example.kyrsach.views;

import com.example.kyrsach.models.User;
import com.example.kyrsach.views.panels.ClientPanel;
import com.example.kyrsach.views.panels.InvestmentPanel;
import com.example.kyrsach.views.panels.SecurityPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainView extends JFrame {
    private JTabbedPane tabbedPane;
    private JButton logoutButton;
    private JLabel userInfoLabel;

    private ClientPanel clientPanel;
    private InvestmentPanel investmentPanel;
    private SecurityPanel securityPanel;

    private User currentUser;

    public MainView(User user) {
        this.currentUser = user;
        setTitle("Система инвестирования - Основное окно");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topPanel.setBackground(new Color(240, 240, 240));

        userInfoLabel = new JLabel("Пользователь: " + currentUser.getUsername() +
                " | Роль: " + (currentUser.getRole().equals("ADMIN") ? "Администратор" : "Пользователь"));
        userInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));

        logoutButton = new JButton("Выход");
        logoutButton.setBackground(new Color(220, 80, 80));
        logoutButton.setForeground(Color.WHITE);

        topPanel.add(userInfoLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();

        clientPanel = new ClientPanel(currentUser.getRole().equals("ADMIN"));
        investmentPanel = new InvestmentPanel();
        securityPanel = new SecurityPanel();

        if (currentUser.getRole().equals("ADMIN")) {
            tabbedPane.addTab("Клиенты", clientPanel);
        }
        tabbedPane.addTab("Инвестиции", investmentPanel);
        tabbedPane.addTab("Ценные бумаги", securityPanel);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    public ClientPanel getClientPanel() { return clientPanel; }
    public InvestmentPanel getInvestmentPanel() { return investmentPanel; }
    public SecurityPanel getSecurityPanel() { return securityPanel; }

    public void addLogoutListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Успех", JOptionPane.INFORMATION_MESSAGE);
    }

    public int showConfirmDialog(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Подтверждение",
                JOptionPane.YES_NO_OPTION);
    }
}