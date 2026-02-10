package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.repository.IAccount;
import org.example.quanlichitieu.model.repository.ICommon;
import org.example.quanlichitieu.model.repository.ISearch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserRepositoryImpl implements IAccount , ICommon<User>, ISearch<User> {
    private final DatabaseConnector instance = DatabaseConnector.getInstance();
    @Override
    public boolean login(String username, String password){
        Connection connection = instance.getConnection();
        String sql = "SELECT username FROM user WHERE username = ? AND password = ? LIMIT 1";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            return preparedStatement.executeQuery().next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean register(String username){
        Connection connection = instance.getConnection();
        String sql = "SELECT username FROM user WHERE username = ? LIMIT 1";
        try(PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            return !preparedStatement.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean forgotPassword(String username, int questionId, String answer){
        Connection connection = instance.getConnection();
        String sql = """
                    SELECT COUNT(u.username) AS user
                    FROM user as u JOIN
                    answer_question as sq ON u.user_id = sq.user_id
                    WHERE u.username = ? AND sq.question_id = ? AND sq.answer_content = ? LIMIT 1
                    """;
        try(PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, questionId);
            preparedStatement.setString(3, answer);
            return preparedStatement.executeQuery().next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean changePassword(int userId, String newPassword) {
        Connection connection = instance.getConnection();
        String sql = "UPDATE user SET password = ? WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setInt(2, userId);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<User> getAllList() {
        List<User> list = new ArrayList<>();
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT user_id, full_name, phone, username, password, roleId
                        FROM user
                    """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql))
        {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()){
                int userId = resultSet.getInt(1);
                String fullName = resultSet.getString(2);
                String phone = resultSet.getString(3);
                String username = resultSet.getString(4);
                String password = resultSet.getString(5);
                int roleId = resultSet.getInt(6);
                User user = new User();
                user.setUserId(userId);
                user.setFullName(fullName);
                user.setPhone(phone);
                user.setUserName(username);
                user.setPassword(password);
                user.setRoleId(roleId);
                list.add(user);
            }
            return list;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public User getObjectById(int id) {

        Connection connection = instance.getConnection();
        String sql = "SELECT user_id, full_name, phone, username, password, roleId FROM user WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setUserId(resultSet.getInt(1));
                user.setFullName(resultSet.getString(2));
                user.setPhone(resultSet.getString(3));
                user.setUserName(resultSet.getString(4));
                user.setPassword(resultSet.getString(5));
                user.setRoleId(resultSet.getInt(6));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean add(User object) {
        Connection connection = instance.getConnection();
        String sql = "INSERT INTO user (full_name, username, password, roleId, phone) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, object.getFullName());
            preparedStatement.setString(2, object.getUserName());
            preparedStatement.setString(3, object.getPassword());
            preparedStatement.setInt(4, object.getRoleId());
            preparedStatement.setString(5, object.getPhone());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update(User object) {
        Connection connection = instance.getConnection();
        String sql = """
                UPDATE user
                SET full_name = ?, phone = ?, username = ?, password = ?, roleId = ?
                WHERE user_id = ?
                """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, object.getFullName());
            preparedStatement.setString(2, object.getPhone());
            preparedStatement.setString(3, object.getUserName());
            preparedStatement.setString(4, object.getPassword());
            preparedStatement.setInt(5, object.getRoleId());
            preparedStatement.setInt(6, object.getUserId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        Connection connection = instance.getConnection();
        String sql = "DELETE FROM user WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    @Override
    public int getMaxId() {
        Connection connection = instance.getConnection();
        String sql = "SELECT MAX(user_id) FROM user";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public User getUserByUsername(String username) {
        Connection connection = instance.getConnection();
        String sql = "SELECT user_id, full_name, phone, username, password, roleId FROM user WHERE username = ? LIMIT 1";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                User user = new User();
                user.setUserId(resultSet.getInt(1));
                user.setFullName(resultSet.getString(2));
                user.setPhone(resultSet.getString(3));
                user.setUserName(resultSet.getString(4));
                user.setPassword(resultSet.getString(5));
                user.setRoleId(resultSet.getInt(6)); // Default role ID, can be changed based on your logic
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<User> searchItem(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllList();
        }
        return getAllList().stream()
                .filter(user -> user.getUserName().toLowerCase().contains(keyword.toLowerCase()) ||
                        user.getFullName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAll() {
        return getAllList();
    }

    @Override
    public boolean updateSecurityQuestion(int userId, int questionId, String answer) {
        Connection connection = instance.getConnection();
        String sql = "UPDATE answer_question SET question_id = ?, answer = ? WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, questionId);
            preparedStatement.setString(2, answer);
            preparedStatement.setInt(3, userId);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}


