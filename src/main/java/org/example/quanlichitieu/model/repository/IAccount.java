package org.example.quanlichitieu.model.repository;

public interface IAccount {
    boolean login(String username, String password);
    boolean register(String username);
    boolean forgotPassword(String username, int questionId, String answer);
    boolean changePassword(int userId, String password);
    boolean updateSecurityQuestion(int userId, int questionId, String answer);
}
