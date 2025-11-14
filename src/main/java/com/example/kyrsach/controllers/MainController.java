package com.example.kyrsach.controllers;

import com.example.kyrsach.services.AuthService;
import com.example.kyrsach.services.ClientService;
import com.example.kyrsach.services.InvestmentService;
import com.example.kyrsach.services.SecurityService;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.views.MainView;
import com.example.kyrsach.views.dialogs.AddClientDialog;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainController {
    private MainView mainView;
    private AuthService authService;
    private ClientService clientService;
    private InvestmentService investmentService;
    private SecurityService securityService;

    private ClientController clientController;
    private InvestmentController investmentController;
    private SecurityController securityController;

    public MainController(MainView mainView, AuthService authService) {
        this.mainView = mainView;
        this.authService = authService;
        this.clientService = new ClientService();
        this.investmentService = new InvestmentService();
        this.securityService = new SecurityService();

        initControllers();
        setupListeners();
        loadInitialData();
    }

    private void initControllers() {
        this.clientController = new ClientController(mainView.getClientPanel(), clientService);
        this.investmentController = new InvestmentController(mainView.getInvestmentPanel(), investmentService);
        this.securityController = new SecurityController(mainView.getSecurityPanel(), securityService);
    }

    private void setupListeners() {
        mainView.addLogoutListener(e -> logout());
    }

    private void loadInitialData() {
        clientController.loadClients();
        investmentController.loadInvestments();
        securityController.loadSecurities();
        securityController.loadSecurityTypes();
    }

    private void logout() {
        int result = mainView.showConfirmDialog("Вы уверены, что хотите выйти?");
        if (result == JOptionPane.YES_OPTION) {
            authService.logout();
            mainView.dispose();

            com.example.kyrsach.views.LoginView loginView = new com.example.kyrsach.views.LoginView();
            AuthController authController = new AuthController(loginView);
            loginView.setVisible(true);

            Logger.info("Пользователь вышел из системы");
        }
    }
}