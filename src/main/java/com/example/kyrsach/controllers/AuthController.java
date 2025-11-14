package com.example.kyrsach.controllers;

import com.example.kyrsach.models.User;
import com.example.kyrsach.services.AuthService;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.utils.Validator;
import com.example.kyrsach.views.LoginView;
import com.example.kyrsach.views.MainView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AuthController {
    private LoginView loginView;
    private AuthService authService;

    public AuthController(LoginView loginView) {
        this.loginView = loginView;
        this.authService = new AuthService();

        setupListeners();
    }

    private void setupListeners() {
        loginView.addLoginListener(new LoginListener());
        loginView.addRegisterListener(new RegisterListener());
    }

    class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = loginView.getUsername();
            String password = loginView.getPassword();

            if (!Validator.isNonEmpty(username) || !Validator.isNonEmpty(password)) {
                loginView.setStatus("Заполните все поля", true);
                return;
            }

            User user = authService.login(username, password);
            if (user != null) {
                loginView.setStatus("Успешный вход", false);
                loginView.dispose();

                MainView mainView = new MainView(user);
                MainController mainController = new MainController(mainView, authService);
                mainView.setVisible(true);
            } else {
                loginView.setStatus("Неверный логин или пароль", true);
            }
        }
    }

    class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = loginView.getUsername();
            String password = loginView.getPassword();

            if (!Validator.isNonEmpty(username) || !Validator.isNonEmpty(password)) {
                loginView.setStatus("Заполните все поля", true);
                return;
            }

            if (!Validator.isValidUsername(username)) {
                loginView.setStatus("Логин должен содержать только буквы, цифры и подчеркивания", true);
                return;
            }

            if (!Validator.isValidPassword(password)) {
                loginView.setStatus("Пароль должен содержать минимум 6 символов", true);
                return;
            }

            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);
            newUser.setEmail(username + "@example.com");
            newUser.setFullName(username);
            newUser.setPhone("+7");

            if (authService.register(newUser)) {
                loginView.setStatus("Регистрация успешна! Теперь войдите в систему", false);
                loginView.clearFields();
            } else {
                loginView.setStatus("Ошибка регистрации. Попробуйте еще раз", true);
            }
        }
    }
}