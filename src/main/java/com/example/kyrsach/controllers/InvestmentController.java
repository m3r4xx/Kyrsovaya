package com.example.kyrsach.controllers;

import com.example.kyrsach.models.Investment;
import com.example.kyrsach.services.InvestmentService;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.views.panels.InvestmentPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

public class InvestmentController {
    private InvestmentPanel investmentPanel;
    private InvestmentService investmentService;

    public InvestmentController(InvestmentPanel investmentPanel, InvestmentService investmentService) {
        this.investmentPanel = investmentPanel;
        this.investmentService = investmentService;

        setupListeners();
    }

    private void setupListeners() {
        investmentPanel.addAddButtonListener(new AddInvestmentListener());
        investmentPanel.addRefreshButtonListener(new RefreshListener());
        investmentPanel.addShowDetailsButtonListener(new ShowDetailsListener());
    }

    public void loadInvestments() {
        SwingUtilities.invokeLater(() -> {
            try {
                var investments = investmentService.getAllInvestments();
                investmentPanel.setInvestments(investments);
                Logger.info("Загружено " + investments.size() + " инвестиций");
            } catch (Exception e) {
                Logger.error("Ошибка загрузки инвестиций: " + e.getMessage());
                JOptionPane.showMessageDialog(investmentPanel, "Ошибка загрузки инвестиций", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    class AddInvestmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JTextField clientIdField = new JTextField();
            JTextField securityIdField = new JTextField();
            JTextField amountField = new JTextField();
            JTextField termMonthsField = new JTextField();

            Object[] message = {
                    "ID Клиента:", clientIdField,
                    "ID Ценной бумаги:", securityIdField,
                    "Сумма инвестиции (руб):", amountField,
                    "Срок (месяцев):", termMonthsField
            };

            int option = JOptionPane.showConfirmDialog(
                    investmentPanel,
                    message,
                    "Добавление инвестиции",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option == JOptionPane.OK_OPTION) {
                try {
                    Investment investment = new Investment();
                    investment.setClientId(Integer.parseInt(clientIdField.getText().trim()));
                    investment.setSecurityId(Integer.parseInt(securityIdField.getText().trim()));
                    investment.setAmount(Double.parseDouble(amountField.getText().trim()));

                    if (!termMonthsField.getText().trim().isEmpty()) {
                        investment.setTermMonths(Integer.parseInt(termMonthsField.getText().trim()));
                    }

                    investment.setInvestmentDate(LocalDate.now());

                    if (investmentService.addInvestment(investment)) {
                        loadInvestments();
                        JOptionPane.showMessageDialog(investmentPanel, "Инвестиция успешно добавлена", "Успех", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(investmentPanel, "Ошибка при добавлении инвестиции", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(investmentPanel, "Проверьте правильность введенных числовых значений", "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    class RefreshListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            loadInvestments();
        }
    }

    class ShowDetailsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Investment selectedInvestment = investmentPanel.getSelectedInvestment();
            if (selectedInvestment == null) {
                JOptionPane.showMessageDialog(investmentPanel, "Выберите инвестицию для просмотра деталей", "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String message = String.format(
                    "Детали инвестиции #%d:\n\n" +
                            "ID Клиента: %d\n" +
                            "ID Ценной бумаги: %d\n" +
                            "Для получения полной информации подключите дополнительные сервисы",
                    selectedInvestment.getId(),
                    selectedInvestment.getClientId(),
                    selectedInvestment.getSecurityId()
            );

            JOptionPane.showMessageDialog(
                    investmentPanel,
                    message,
                    "Детали инвестиции",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}