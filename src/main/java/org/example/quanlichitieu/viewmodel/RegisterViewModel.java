package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.AnswerQuestion;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.Service;

public class RegisterViewModel {
    private final ObservableList<Question> list = FXCollections.observableArrayList();
    private final ObjectProperty<Question> question = new SimpleObjectProperty<>();
    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty fullName= new SimpleStringProperty("");
    private final StringProperty phoneNumber = new SimpleStringProperty("");
    private final StringProperty answer = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");
    private final Service service;

    public RegisterViewModel(){
        service = new Service();
        list.addAll(service.getAllQuestion());
    }

    public void registerProcess() {
        String username = this.username.get();
        String password = this.password.get();
        String fullName = this.fullName.get();
        String phoneNumber = this.phoneNumber.get();
        String answer = this.answer.get();
        Question question = this.question.get();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || phoneNumber.isEmpty() || answer.isEmpty() || question == null) {
            message.set("Vui lòng điền đầy đủ thông tin !");
            return;
        }

        if (!phoneNumber.matches("\\d{10}")) {
            message.set("Số điện thoại phải có đúng 10 chữ số!");
            return;
        }

        boolean registerStatus = service.userRegister(username);
        if (registerStatus) {
            User user = new User();
            user.setUserName(username);
            user.setFullName(fullName);
            user.setPhone(phoneNumber);
            user.setPassword(password);
            user.setRoleId(UserRole.ADMIN.getId());
            service.addUser(user);
            int userId = service.getMaxUserId();
            int questionId = service.getQuestionIdByContent(question.getQuestionContent());
            AnswerQuestion answerQuestion = new AnswerQuestion();
            answerQuestion.setAnswerContent(answer);
            answerQuestion.setQuestionId(questionId);
            answerQuestion.setUserId(userId);
            service.addAnswerQuestion(answerQuestion);
            message.set("Đăng ký thành công");
        } else {
            message.set("Đăng ký thất bại");
        }
    }

    public ObservableList<Question> getListQuestion() {
        return list;
    }
    public StringProperty usernameProperty() {
        return username;
    }
    public StringProperty passwordProperty() {
        return password;
    }
    public StringProperty fullNameProperty() {
        return fullName;
    }
    public StringProperty phoneNumberProperty() {
        return phoneNumber;
    }
    public StringProperty answerProperty() {
        return answer;
    }
    public ObjectProperty<Question> questionProperty() {
        return question;
    }
    public StringProperty messageProperty() {
        return message;
    }


}
