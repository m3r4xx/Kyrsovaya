package com.example.kyrsach.services;

import com.example.kyrsach.dao.UserDAO;
import com.example.kyrsach.models.User;
import com.example.kyrsach.utils.Logger;
import com.example.kyrsach.utils.Validator;

public class AuthService {
    private UserDAO userDAO;
    private User currentUser;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User login(String username, String password) {
        if (!Validator.isNonEmpty(username) || !Validator.isNonEmpty(password)) {
            Logger.warning("Попытка входа с пустыми данными");
            return null;
        }

        User user = userDAO.authenticate(username, password);
        if (user != null) {
            currentUser = user;
            Logger.info("Пользователь " + username + " успешно вошел в систему");
            return user;
        } else {
            Logger.warning("Неудачная попытка входа для пользователя: " + username);
            return null;
        }
    }

    public boolean register(User user) {
        if (!Validator.isValidUsername(user.getUsername())) {
            Logger.warning("Некорректное имя пользователя: " + user.getUsername());
            return false;
        }

        if (!Validator.isValidPassword(user.getPassword())) {
            Logger.warning("Некорректный пароль");
            return false;
        }

        if (!Validator.isValidEmail(user.getEmail())) {
            Logger.warning("Некорректный email: " + user.getEmail());
            return false;
        }

        if (userDAO.isUsernameExists(user.getUsername())) {
            Logger.warning("Пользователь с именем " + user.getUsername() + " уже существует");
            return false;
        }

        return userDAO.register(user);
    }

    public boolean updateProfile(User user) {
        if (currentUser == null) {
            Logger.warning("Попытка обновления профиля без авторизации");
            return false;
        }

        user.setId(currentUser.getId());
        boolean result = userDAO.updateUser(user);
        if (result) {
            currentUser = user;
            Logger.info("Профиль пользователя " + user.getUsername() + " обновлен");
        }
        return result;
    }

    public boolean changePassword(String newPassword) {
        if (currentUser == null) {
            Logger.warning("Попытка смены пароля без авторизации");
            return false;
        }

        if (!Validator.isValidPassword(newPassword)) {
            Logger.warning("Некорректный новый пароль");
            return false;
        }

        return userDAO.changePassword(currentUser.getId(), newPassword);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        if (currentUser != null) {
            Logger.info("Пользователь " + currentUser.getUsername() + " вышел из системы");
            currentUser = null;
        }
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    public boolean isUser() {
        return currentUser != null && "USER".equals(currentUser.getRole());
    }
}