package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.model.entity.AnswerQuestion;
import org.example.quanlichitieu.model.repository.ICommon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class AnswerQuestionRepositoryImpl implements ICommon<AnswerQuestion> {
    private final DatabaseConnector instance = DatabaseConnector.getInstance();


    @Override
    public List<AnswerQuestion> getAllList() {
        return List.of();
    }

    @Override
    public AnswerQuestion getObjectById(int id) {
        return null;
    }

    @Override
    public boolean add(AnswerQuestion object) {
        Connection connection = instance.getConnection();
        String sql = "INSERT INTO answer_question (answer_content, question_id, user_id) VALUES (?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, object.getAnswerContent());
            preparedStatement.setInt(2, object.getQuestionId());
            preparedStatement.setInt(3, object.getUserId());
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean update(AnswerQuestion object) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        // Current implementation does nothing, so it returns false
        return false;
    }

    @Override
    public int getMaxId() {
        return 0;
    }
}
