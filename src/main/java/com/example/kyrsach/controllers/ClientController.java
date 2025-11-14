package com.example.kyrsach.controllers;

import com.example.kyrsach.models.Client;
import com.example.kyrsach.services.ClientService;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.views.dialogs.AddClientDialog;
import com.example.kyrsach.views.panels.ClientPanel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ClientController {
    private ClientPanel clientPanel;
    private ClientService clientService;

    public ClientController(ClientPanel clientPanel, ClientService clientService) {
        this.clientPanel = clientPanel;
        this.clientService = clientService;

        setupListeners();
    }

    private void setupListeners() {
        clientPanel.addAddButtonListener(new AddClientListener());
        clientPanel.addEditButtonListener(new EditClientListener());
        clientPanel.addDeleteButtonListener(new DeleteClientListener());
        clientPanel.addRefreshButtonListener(new RefreshListener());
        clientPanel.addSearchButtonListener(new SearchListener());
    }

    public void loadClients() {
        SwingUtilities.invokeLater(() -> {
            try {
                var clients = clientService.getAllClients();
                clientPanel.setClients(clients);
                Logger.info("Загружено " + clients.size() + " клиентов");
            } catch (Exception e) {
                Logger.error("Ошибка загрузки клиентов: " + e.getMessage());
                JOptionPane.showMessageDialog(clientPanel, "Ошибка загрузки клиентов", "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    class AddClientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            AddClientDialog dialog = new AddClientDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(clientPanel),
                    "Добавление клиента"
            );

            dialog.addSaveButtonListener(ev -> {
                Client client = dialog.getClient();
                if (clientService.addClient(client)) {
                    dialog.dispose();
                    loadClients();
                    JOptionPane.showMessageDialog(clientPanel, "Клиент успешно добавлен", "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    dialog.showError("Ошибка при добавлении клиента. Проверьте введенные данные.");
                }
            });

            dialog.setVisible(true);
        }
    }

    class EditClientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Client selectedClient = clientPanel.getSelectedClient();
            if (selectedClient == null) {
                JOptionPane.showMessageDialog(clientPanel, "Выберите клиента для редактирования", "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }

            AddClientDialog dialog = new AddClientDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(clientPanel),
                    "Редактирование клиента",
                    selectedClient
            );

            dialog.addSaveButtonListener(ev -> {
                Client updatedClient = dialog.getClient();
                updatedClient.setId(selectedClient.getId());

                if (clientService.updateClient(updatedClient)) {
                    dialog.dispose();
                    loadClients();
                    JOptionPane.showMessageDialog(clientPanel, "Клиент успешно обновлен", "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    dialog.showError("Ошибка при обновлении клиента. Проверьте введенные данные.");
                }
            });

            dialog.setVisible(true);
        }
    }

    class DeleteClientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Client selectedClient = clientPanel.getSelectedClient();
            if (selectedClient == null) {
                JOptionPane.showMessageDialog(clientPanel, "Выберите клиента для удаления", "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int result = JOptionPane.showConfirmDialog(
                    clientPanel,
                    "Вы уверены, что хотите удалить клиента: " + selectedClient.getName() + "?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION
            );

            if (result == JOptionPane.YES_OPTION) {
                if (clientService.deleteClient(selectedClient.getId())) {
                    loadClients();
                    JOptionPane.showMessageDialog(clientPanel, "Клиент успешно удален", "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(clientPanel, "Ошибка при удалении клиента", "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    class RefreshListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            clientPanel.clearSearch();
            loadClients();
        }
    }

    class SearchListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String searchTerm = clientPanel.getSearchTerm();
            if (searchTerm.isEmpty()) {
                loadClients();
                return;
            }

            SwingUtilities.invokeLater(() -> {
                try {
                    var clients = clientService.searchClients(searchTerm);
                    clientPanel.setClients(clients);
                    Logger.info("Найдено " + clients.size() + " клиентов по запросу: " + searchTerm);
                } catch (Exception ex) {
                    Logger.error("Ошибка поиска клиентов: " + ex.getMessage());
                }
            });
        }
    }
}