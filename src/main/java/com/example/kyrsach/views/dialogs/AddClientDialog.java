package com.example.kyrsach.views.dialogs;

import com.example.kyrsach.models.Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class AddClientDialog extends JDialog {
    private JTextField nameField;
    private JComboBox<String> ownershipTypeCombo;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField contactPersonField;
    private JTextField emailField;
    private JTextField registrationDateField;

    private JButton saveButton;
    private JButton cancelButton;

    private boolean saved = false;

    public AddClientDialog(JFrame parent, String title) {
        super(parent, title, true);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    public AddClientDialog(JFrame parent, String title, Client client) {
        this(parent, title);
        fillFields(client);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Название*:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        nameField = new JTextField(25);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Тип собственности*:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        ownershipTypeCombo = new JComboBox<>(new String[]{"ООО", "ИП", "АО", "ПАО", "ЗАО"});
        formPanel.add(ownershipTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Адрес*:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        addressField = new JTextField(25);
        formPanel.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Телефон*:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        phoneField = new JTextField(25);
        formPanel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Контактное лицо:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 1.0;
        contactPersonField = new JTextField(25);
        formPanel.add(contactPersonField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 1.0;
        emailField = new JTextField(25);
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        formPanel.add(new JLabel("Дата регистрации:"), gbc);
        gbc.gridx = 1; gbc.gridy = 6; gbc.weightx = 1.0;
        registrationDateField = new JTextField(25);
        registrationDateField.setText(java.time.LocalDate.now().toString());
        formPanel.add(registrationDateField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveButton = new JButton("Сохранить");
        cancelButton = new JButton("Отмена");

        saveButton.setBackground(new Color(0, 120, 0));
        saveButton.setForeground(Color.WHITE);
        cancelButton.setBackground(new Color(220, 80, 80));
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        cancelButton.addActionListener(e -> {
            saved = false;
            dispose();
        });
    }

    private void fillFields(Client client) {
        if (client != null) {
            nameField.setText(client.getName());
            ownershipTypeCombo.setSelectedItem(client.getOwnershipType());
            addressField.setText(client.getAddress());
            phoneField.setText(client.getPhone());
            contactPersonField.setText(client.getContactPerson());
            emailField.setText(client.getEmail());
            registrationDateField.setText(client.getRegistrationDate());
        }
    }

    public Client getClient() {
        Client client = new Client();
        client.setName(nameField.getText().trim());
        client.setOwnershipType((String) ownershipTypeCombo.getSelectedItem());
        client.setAddress(addressField.getText().trim());
        client.setPhone(phoneField.getText().trim());
        client.setContactPerson(contactPersonField.getText().trim());
        client.setEmail(emailField.getText().trim());
        client.setRegistrationDate(registrationDateField.getText().trim());
        return client;
    }

    public boolean isSaved() {
        return saved;
    }

    public void addSaveButtonListener(ActionListener listener) {
        saveButton.addActionListener(listener);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}