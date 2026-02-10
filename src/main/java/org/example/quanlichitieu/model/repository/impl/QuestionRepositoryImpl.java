package org.example.quanlichitieu.model.repository.impl;

import org.example.quanlichitieu.config.DatabaseConnector;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.model.repository.ICommon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class QuestionRepositoryImpl implements ICommon<Question> {
    private final DatabaseConnector instance = DatabaseConnector.getInstance();


    @Override
    public List<Question> getAllList() {
        Connection connection = instance.getConnection();
        List<Question> lstQuestions = new ArrayList<>();
        String sql = "SELECT * FROM question";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int questionId = resultSet.getInt("question_id");
                String questionContent = resultSet.getString("question_content");
                lstQuestions.add(new Question(questionId, questionContent));
            }
            return lstQuestions;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lstQuestions;
    }

    @Override
    public Question getObjectById(int id) {
        return null;
    }

    @Override
    public boolean add(Question object) {
        return false;
    }

    @Override
    public boolean update(Question object) {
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
    
    public int getQuestionIdByContent(String questionContent) {
        Connection connection = instance.getConnection();
        String sql = "SELECT question_id FROM question WHERE question_content = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, questionContent);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("question_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}
