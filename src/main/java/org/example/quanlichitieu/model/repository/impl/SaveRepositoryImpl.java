package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.constant.PeriodTerm;
import org.example.quanlichitieu.model.entity.Save;
import org.example.quanlichitieu.model.repository.ICommon;
import org.example.quanlichitieu.model.repository.ISave;
import org.example.quanlichitieu.model.repository.ISearch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SaveRepositoryImpl implements ICommon<Save> , ISave, ISearch<Save> {
    private final DatabaseConnector instance = DatabaseConnector.getInstance();

    @Override
    public double getTotalSaveForUser(int userId) {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT COALESCE(SUM(amount), 0) as total FROM save WHERE user_id = ?")) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                double total = resultSet.getDouble("total");
                System.out.println("Total savings for user " + userId + ": " + total); // Debug log
                return total;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public double getTotalSaveForAllUsers() {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT COALESCE(SUM(amount), 0) as total FROM save")) {
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public Save getSaveById(int saveId) {
        Connection connection = instance.getConnection();
        String sql = """
                        SELECT save_transaction_id, amount, target_amount, term, date, user_id, saving_name
                        FROM save
                        WHERE save_transaction_id = ?
                     """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, saveId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return setUpSave(resultSet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Save> getAllSavesForUser(int userId) {
        List<Save> saves = new ArrayList<>();
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT s.save_transaction_id, s.amount, s.target_amount, s.saving_name, s.term, s.user_id, s.date, u.full_name " +
                     "FROM save s " +
                     "JOIN user u ON s.user_id = u.user_id " +
                     "WHERE s.user_id = ?")) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Save save = new Save();
                save.setSaveId(resultSet.getInt("save_transaction_id"));
                save.setAmount(resultSet.getDouble("amount"));
                save.setTargetAmount(resultSet.getDouble("target_amount"));
                save.setSavingName(resultSet.getString("saving_name"));
                save.setPeriodTerm(PeriodTerm.valueOf(resultSet.getString("term")));
                save.setUserId(resultSet.getInt("user_id"));
                save.setDateTime(resultSet.getTimestamp("date").toLocalDateTime());
                save.setFullName(resultSet.getString("full_name"));
                saves.add(save);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saves;
    }

    @Override
    public List<Save> getAllList() {
        List<Save> saveList = new ArrayList<>();
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT s.save_transaction_id, s.amount, s.target_amount, s.saving_name as saving_name, s.term, s.user_id, s.date, u.full_name FROM save s JOIN user u ON s.user_id = u.user_id")) {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Save save = new Save();
                save.setSaveId(resultSet.getInt("save_transaction_id"));
                save.setAmount(resultSet.getDouble("amount"));
                save.setTargetAmount(resultSet.getDouble("target_amount"));
                save.setSavingName(resultSet.getString("saving_name"));
                save.setPeriodTerm(PeriodTerm.valueOf(resultSet.getString("term")));
                save.setUserId(resultSet.getInt("user_id"));
                save.setDateTime(resultSet.getTimestamp("date").toLocalDateTime());
                save.setFullName(resultSet.getString("full_name"));
                saveList.add(save);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saveList;
    }

    @Override
    public Save getObjectById(int id) {
        return null;
    }

    @Override
    public boolean add(Save object) {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "INSERT INTO save (amount, target_amount, saving_name, term, user_id, date) VALUES (?, ?, ?, ?, ?, ?)")) {
            preparedStatement.setDouble(1, object.getAmount());
            preparedStatement.setDouble(2, object.getTargetAmount());
            preparedStatement.setString(3, object.getSavingName());
            preparedStatement.setString(4, object.getPeriodTerm().name());
            preparedStatement.setInt(5, object.getUserId());
            preparedStatement.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update(Save object) {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "UPDATE save SET amount = ?, target_amount = ?, saving_name = ?, term = ? WHERE save_transaction_id = ?")) {
            preparedStatement.setDouble(1, object.getAmount());
            preparedStatement.setDouble(2, object.getTargetAmount());
            preparedStatement.setString(3, object.getSavingName());
            preparedStatement.setString(4, object.getPeriodTerm().name());
            preparedStatement.setInt(5, object.getSaveId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "DELETE FROM save WHERE save_transaction_id = ?")) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public double getTotalSavingsAddedForUserByMonth(int userId, int year, int month) {
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT SUM(amount) as total FROM save WHERE user_id = ? AND YEAR(created_at) = ? AND MONTH(created_at) = ?")) {
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, year);
            preparedStatement.setInt(3, month);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public int getMaxId() {
        return 0;
    }

    @Override
    public List<Save> findAll() {
        return getAllList();
    }

    @Override
    public List<Save> searchItem(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllList();
        }
        String searchKeyword = keyword.toLowerCase().trim();
        return getAllList().stream()
                .filter(save -> {
                    String savingName = save.getSavingName();
                    return savingName != null && savingName.toLowerCase().contains(searchKeyword);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Save> getAllSaving(int userId) {
        List<Save> saveList = new ArrayList<>();
        try (Connection connection = DatabaseConnector.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT s.save_transaction_id, s.amount, s.target_amount, s.saving_name as saving_name, s.term, s.user_id, s.date, u.full_name FROM save s JOIN user u ON s.user_id = u.user_id WHERE s.user_id = ?")) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Save save = new Save();
                save.setSaveId(resultSet.getInt("save_transaction_id"));
                save.setAmount(resultSet.getDouble("amount"));
                save.setTargetAmount(resultSet.getDouble("target_amount"));
                save.setSavingName(resultSet.getString("saving_name"));
                save.setPeriodTerm(PeriodTerm.valueOf(resultSet.getString("term")));
                save.setUserId(resultSet.getInt("user_id"));
                save.setDateTime(resultSet.getTimestamp("date").toLocalDateTime());
                save.setFullName(resultSet.getString("full_name"));
                saveList.add(save);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saveList;
    }

    private Save setUpSave(ResultSet resultSet) throws SQLException {
        Save save = new Save();
        save.setSaveId(resultSet.getInt("save_transaction_id"));
        save.setAmount(resultSet.getDouble("amount"));
        save.setTargetAmount(resultSet.getDouble("target_amount"));
        save.setSavingName(resultSet.getString("saving_name"));
        save.setPeriodTerm(PeriodTerm.valueOf(resultSet.getString("term")));
        save.setUserId(resultSet.getInt("user_id"));
        save.setDateTime(resultSet.getTimestamp("date").toLocalDateTime());
        return save;
    }
}
