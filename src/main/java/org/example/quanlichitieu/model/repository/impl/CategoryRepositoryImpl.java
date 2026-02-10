package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.model.entity.Category;
import org.example.quanlichitieu.model.repository.ICommon;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepositoryImpl implements ICommon<Category> {

    private final DatabaseConnector instance = DatabaseConnector.getInstance();

    @Override
    public List<Category> getAllList() {
        List<Category> categories = new ArrayList<>();
        Connection connection = instance.getConnection();
        String sql = "SELECT * FROM category";
        try (var preparedStatement = connection.prepareStatement(sql);
             var resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                int id = resultSet.getInt(1);
                String name = resultSet.getString(2);
                String type = resultSet.getString(3);
                categories.add(new Category(id, name, type));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return categories;
    }

    @Override
    public Category getObjectById(int id) {
        return null;
    }

    @Override
    public boolean add(Category object) {
        return false;
    }

    @Override
    public boolean update(Category object) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }

    @Override
    public int getMaxId() {
        return 0;
    }
}
