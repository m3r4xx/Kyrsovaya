package com.example.kyrsach.views.panels;

import com.example.kyrsach.models.Client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class ClientPanel extends JPanel {
    private JTable clientTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JTextField searchField;
    private JButton searchButton;
    private boolean isAdmin;

    public ClientPanel(boolean isAdmin) {
        this.isAdmin = isAdmin;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Поиск:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        searchButton = new JButton("Найти");
        searchPanel.add(searchButton);

        tableModel = new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("Название");
        tableModel.addColumn("Тип собственности");
        tableModel.addColumn("Адрес");
        tableModel.addColumn("Телефон");
        tableModel.addColumn("Контактное лицо");
        tableModel.addColumn("Email");

        clientTable = new JTable(tableModel);
        clientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(clientTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        if (isAdmin) {
            addButton = new JButton("Добавить клиента");
            editButton = new JButton("Редактировать");
            deleteButton = new JButton("Удалить");

            addButton.setBackground(new Color(0, 120, 0));
            addButton.setForeground(Color.WHITE);
            editButton.setBackground(new Color(70, 130, 180));
            editButton.setForeground(Color.WHITE);
            deleteButton.setBackground(new Color(220, 80, 80));
            deleteButton.setForeground(Color.WHITE);

            buttonPanel.add(addButton);
            buttonPanel.add(editButton);
            buttonPanel.add(deleteButton);
        }

        refreshButton = new JButton("Обновить");
        refreshButton.setBackground(new Color(100, 100, 100));
        refreshButton.setForeground(Color.WHITE);
        buttonPanel.add(refreshButton);

        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void setClients(List<Client> clients) {
        tableModel.setRowCount(0);
        for (Client client : clients) {
            tableModel.addRow(new Object[]{
                    client.getId(),
                    client.getName(),
                    client.getOwnershipType(),
                    client.getAddress(),
                    client.getPhone(),
                    client.getContactPerson(),
                    client.getEmail()
            });
        }
    }

    public Client getSelectedClient() {
        int selectedRow = clientTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }

        Client client = new Client();
        client.setId((Integer) tableModel.getValueAt(selectedRow, 0));
        client.setName((String) tableModel.getValueAt(selectedRow, 1));
        client.setOwnershipType((String) tableModel.getValueAt(selectedRow, 2));
        client.setAddress((String) tableModel.getValueAt(selectedRow, 3));
        client.setPhone((String) tableModel.getValueAt(selectedRow, 4));
        client.setContactPerson((String) tableModel.getValueAt(selectedRow, 5));
        client.setEmail((String) tableModel.getValueAt(selectedRow, 6));

        return client;
    }

    public String getSearchTerm() {
        return searchField.getText().trim();
    }

    public void clearSearch() {
        searchField.setText("");
    }

    public void addAddButtonListener(ActionListener listener) {
        if (addButton != null) {
            addButton.addActionListener(listener);
        }
    }

    public void addEditButtonListener(ActionListener listener) {
        if (editButton != null) {
            editButton.addActionListener(listener);
        }
    }

    public void addDeleteButtonListener(ActionListener listener) {
        if (deleteButton != null) {
            deleteButton.addActionListener(listener);
        }
    }

    public void addRefreshButtonListener(ActionListener listener) {
        refreshButton.addActionListener(listener);
    }

    public void addSearchButtonListener(ActionListener listener) {
        searchButton.addActionListener(listener);
    }

    public boolean isAdmin() {
        return isAdmin;
    }
}