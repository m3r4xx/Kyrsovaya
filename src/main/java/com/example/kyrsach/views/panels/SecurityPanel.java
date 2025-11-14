package com.example.kyrsach.views.panels;

import com.example.kyrsach.models.Security;
import com.example.kyrsach.models.SecurityType;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class SecurityPanel extends JPanel {
    private JTable securityTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton showHistoryButton;
    private JComboBox<String> typeFilterCombo;

    public SecurityPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Фильтр по типу:"));
        typeFilterCombo = new JComboBox<>();
        typeFilterCombo.addItem("Все типы");
        filterPanel.add(typeFilterCombo);

        tableModel = new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("Название");
        tableModel.addColumn("Тикер");
        tableModel.addColumn("Тип");
        tableModel.addColumn("Эмитент");
        tableModel.addColumn("Текущая цена");
        tableModel.addColumn("Валюта");
        tableModel.addColumn("Дивидендная yield");
        tableModel.addColumn("Дата погашения");
        tableModel.addColumn("Купонная ставка");

        securityTable = new JTable(tableModel);
        securityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(securityTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        refreshButton = new JButton("Обновить");
        showHistoryButton = new JButton("История цен");

        refreshButton.setBackground(new Color(100, 100, 100));
        refreshButton.setForeground(Color.WHITE);
        showHistoryButton.setBackground(new Color(70, 130, 180));
        showHistoryButton.setForeground(Color.WHITE);

        buttonPanel.add(refreshButton);
        buttonPanel.add(showHistoryButton);

        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void setSecurities(List<Security> securities) {
        tableModel.setRowCount(0);
        for (Security security : securities) {
            tableModel.addRow(new Object[]{
                    security.getId(),
                    security.getName(),
                    security.getTicker(),
                    security.getSecurityTypeId(),
                    security.getIssuer(),
                    String.format("%,.2f", security.getCurrentPrice()),
                    security.getCurrency(),
                    security.getDividendYield() != null ? String.format("%.2f%%", security.getDividendYield()) : "-",
                    security.getMaturityDate() != null ? security.getMaturityDate() : "-",
                    security.getCouponRate() != null ? String.format("%.2f%%", security.getCouponRate()) : "-"
            });
        }
    }

    public void setSecurityTypes(List<SecurityType> types) {
        typeFilterCombo.removeAllItems();
        typeFilterCombo.addItem("Все типы");
        for (SecurityType type : types) {
            typeFilterCombo.addItem(type.getName());
        }
    }

    public Security getSelectedSecurity() {
        int selectedRow = securityTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }

        Security security = new Security();
        security.setId((Integer) tableModel.getValueAt(selectedRow, 0));
        security.setName((String) tableModel.getValueAt(selectedRow, 1));
        security.setTicker((String) tableModel.getValueAt(selectedRow, 2));
        return security;
    }

    public String getSelectedTypeFilter() {
        String selected = (String) typeFilterCombo.getSelectedItem();
        return "Все типы".equals(selected) ? null : selected;
    }

    public void addRefreshButtonListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void addShowHistoryButtonListener(ActionListener listener) {
        showHistoryButton.addActionListener(listener);
    }

    public void addTypeFilterListener(ActionListener listener) {
        typeFilterCombo.addActionListener(listener);
    }
}