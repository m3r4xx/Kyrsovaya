package com.example.kyrsach.services;

import com.example.kyrsach.dao.ClientDAO;
import com.example.kyrsach.models.Client;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.utils.Validator;

import java.util.List;

public class ClientService {
    private ClientDAO clientDAO;

    public ClientService() {
        this.clientDAO = new ClientDAO();
    }

    public List<Client> getAllClients() {
        return clientDAO.getAllClients();
    }

    public Client getClientById(int id) {
        return clientDAO.getClientById(id);
    }

    public boolean addClient(Client client) {
        if (!validateClient(client)) {
            return false;
        }

        return clientDAO.addClient(client);
    }

    public boolean updateClient(Client client) {
        if (!validateClient(client)) {
            return false;
        }

        if (client.getId() <= 0) {
            Logger.warning("Попытка обновления клиента с некорректным ID");
            return false;
        }

        return clientDAO.updateClient(client);
    }

    public boolean deleteClient(int id) {
        if (id <= 0) {
            Logger.warning("Попытка удаления клиента с некорректным ID");
            return false;
        }

        return clientDAO.deleteClient(id);
    }

    public List<Client> searchClients(String searchTerm) {
        if (!Validator.isNonEmpty(searchTerm)) {
            return getAllClients();
        }

        return clientDAO.searchClients(searchTerm.trim());
    }

    private boolean validateClient(Client client) {
        if (!Validator.isNonEmpty(client.getName())) {
            Logger.warning("Попытка сохранения клиента без названия");
            return false;
        }

        if (!Validator.isNonEmpty(client.getOwnershipType())) {
            Logger.warning("Попытка сохранения клиента без типа собственности");
            return false;
        }

        if (!Validator.isNonEmpty(client.getAddress())) {
            Logger.warning("Попытка сохранения клиента без адреса");
            return false;
        }

        if (!Validator.isNonEmpty(client.getPhone())) {
            Logger.warning("Попытка сохранения клиента без телефона");
            return false;
        }

        if (!Validator.isValidPhone(client.getPhone())) {
            Logger.warning("Некорректный формат телефона: " + client.getPhone());
            return false;
        }

        if (Validator.isNonEmpty(client.getEmail()) && !Validator.isValidEmail(client.getEmail())) {
            Logger.warning("Некорректный формат email: " + client.getEmail());
            return false;
        }

        return true;
    }
}