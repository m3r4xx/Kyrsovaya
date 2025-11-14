package com.example.kyrsach.views.panels;

import com.example.kyrsach.models.Investment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class InvestmentPanel extends JPanel {
    private JTable investmentTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton refreshButton;
    private JButton showDetailsButton;

    public InvestmentPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.add(new JLabel("Инвестиционные портфели"));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Активные инвестиции"));

        tableModel = new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("ID Клиента");
        tableModel.addColumn("ID Ценной бумаги");
        tableModel.addColumn("Сумма");
        tableModel.addColumn("Количество");
        tableModel.addColumn("Цена покупки");
        tableModel.addColumn("Дата инвестиции");
        tableModel.addColumn("Срок (мес)");
        tableModel.addColumn("Ожидаемая прибыль");
        tableModel.addColumn("Фактическая прибыль");
        tableModel.addColumn("Статус");

        investmentTable = new JTable(tableModel);
        investmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(investmentTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Добавить инвестицию");
        refreshButton = new JButton("Обновить");
        showDetailsButton = new JButton("Детали");

        addButton.setBackground(new Color(0, 120, 0));
        addButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(100, 100, 100));
        refreshButton.setForeground(Color.WHITE);
        showDetailsButton.setBackground(new Color(70, 130, 180));
        showDetailsButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(showDetailsButton);

        add(statsPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void setInvestments(List<Investment> investments) {
        tableModel.setRowCount(0);
        for (Investment investment : investments) {
            tableModel.addRow(new Object[]{
                    investment.getId(),
                    investment.getClientId(),
                    investment.getSecurityId(),
                    String.format("%,.2f руб.", investment.getAmount()),
                    String.format("%,.4f", investment.getQuantity()),
                    String.format("%,.2f руб.", investment.getPurchasePrice()),
                    investment.getInvestmentDate(),
                    investment.getTermMonths(),
                    String.format("%,.2f руб.", investment.getExpectedProfit()),
                    String.format("%,.2f руб.", investment.getActualProfit()),
                    investment.getStatus()
            });
        }
    }

    public Investment getSelectedInvestment() {
        int selectedRow = investmentTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }

        Investment investment = new Investment();
        investment.setId((Integer) tableModel.getValueAt(selectedRow, 0));
        investment.setClientId((Integer) tableModel.getValueAt(selectedRow, 1));
        investment.setSecurityId((Integer) tableModel.getValueAt(selectedRow, 2));
        return investment;
    }

    public void addAddButtonListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public void addRefreshButtonListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void addShowDetailsButtonListener(ActionListener listener) {
        showDetailsButton.addActionListener(listener);
    }
}