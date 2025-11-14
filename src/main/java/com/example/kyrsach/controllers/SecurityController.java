package com.example.kyrsach.controllers;

import com.example.kyrsach.models.PriceHistory;
import com.example.kyrsach.models.Security;
import com.example.kyrsach.services.SecurityService;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.views.panels.SecurityPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SecurityController {
    private SecurityPanel securityPanel;
    private SecurityService securityService;

    public SecurityController(SecurityPanel securityPanel, SecurityService securityService) {
        this.securityPanel = securityPanel;
        this.securityService = securityService;

        setupListeners();
    }

    private void setupListeners() {
        securityPanel.addRefreshButtonListener(new RefreshListener());
        securityPanel.addShowHistoryButtonListener(new ShowHistoryListener());
        securityPanel.addTypeFilterListener(new TypeFilterListener());
    }

    public void loadSecurities() {
        SwingUtilities.invokeLater(() -> {
            try {
                String selectedType = securityPanel.getSelectedTypeFilter();
                List<Security> securities;

                if (selectedType == null) {
                    securities = securityService.getAllSecurities();
                } else {
                    securities = securityService.getAllSecurities();
                }

                securityPanel.setSecurities(securities);
                Logger.info("Загружено " + securities.size() + " ценных бумаг");
            } catch (Exception e) {
                Logger.error("Ошибка загрузки ценных бумаг: " + e.getMessage());
                JOptionPane.showMessageDialog(securityPanel, "Ошибка загрузки ценных бумаг", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void loadSecurityTypes() {
        SwingUtilities.invokeLater(() -> {
            try {
                var types = securityService.getAllSecurityTypes();
                securityPanel.setSecurityTypes(types);
            } catch (Exception e) {
                Logger.error("Ошибка загрузки типов ценных бумаг: " + e.getMessage());
            }
        });
    }

    class RefreshListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            loadSecurities();
        }
    }

    class ShowHistoryListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Security selectedSecurity = securityPanel.getSelectedSecurity();
            if (selectedSecurity == null) {
                JOptionPane.showMessageDialog(securityPanel, "Выберите ценную бумагу для просмотра истории", "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }

            showPriceHistory(selectedSecurity.getId());
        }
    }

    class TypeFilterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            loadSecurities();
        }
    }

    private void showPriceHistory(int securityId) {
        try {
            List<PriceHistory> history = securityService.getPriceHistory(securityId);

            JDialog historyDialog = new JDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(securityPanel),
                    "История цен",
                    true
            );
            historyDialog.setSize(500, 400);
            historyDialog.setLocationRelativeTo(securityPanel);

            DefaultTableModel historyModel = new DefaultTableModel();
            historyModel.addColumn("Дата");
            historyModel.addColumn("Цена");
            historyModel.addColumn("Объем");
            historyModel.addColumn("Изменение %");

            for (PriceHistory priceHistory : history) {
                historyModel.addRow(new Object[]{
                        priceHistory.getDate(),
                        String.format("%,.2f", priceHistory.getPrice()),
                        priceHistory.getVolume() != null ? String.format("%,d", priceHistory.getVolume()) : "-",
                        priceHistory.getChangePercent() != null ?
                                String.format("%.2f%%", priceHistory.getChangePercent()) : "-"
                });
            }

            JTable historyTable = new JTable(historyModel);
            JScrollPane scrollPane = new JScrollPane(historyTable);

            JButton updatePriceButton = new JButton("Обновить цену");
            updatePriceButton.addActionListener(ev -> {
                String newPriceStr = JOptionPane.showInputDialog(
                        historyDialog,
                        "Введите новую цену:",
                        "Обновление цены",
                        JOptionPane.QUESTION_MESSAGE
                );

                if (newPriceStr != null && !newPriceStr.trim().isEmpty()) {
                    try {
                        double newPrice = Double.parseDouble(newPriceStr.trim());
                        if (securityService.updateSecurityPrice(securityId, newPrice)) {
                            JOptionPane.showMessageDialog(historyDialog, "Цена успешно обновлена", "Успех", JOptionPane.INFORMATION_MESSAGE);
                            historyDialog.dispose();
                            loadSecurities();
                            showPriceHistory(securityId);
                        } else {
                            JOptionPane.showMessageDialog(historyDialog, "Ошибка обновления цены", "Ошибка", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(historyDialog, "Введите корректное числовое значение", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(updatePriceButton);

            historyDialog.setLayout(new BorderLayout());
            historyDialog.add(scrollPane, BorderLayout.CENTER);
            historyDialog.add(buttonPanel, BorderLayout.SOUTH);

            historyDialog.setVisible(true);

        } catch (Exception ex) {
            Logger.error("Ошибка загрузки истории цен: " + ex.getMessage());
            JOptionPane.showMessageDialog(securityPanel, "Ошибка загрузки истории цен", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}