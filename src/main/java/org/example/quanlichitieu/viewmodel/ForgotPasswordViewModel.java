package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.model.service.Service;

public class ForgotPasswordViewModel {
    @Getter
    private final ObservableList<Question> listQuestion = FXCollections.observableArrayList();
    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty answer = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");
    private final ObjectProperty<Question> question = new SimpleObjectProperty<>();
    private final StringProperty newPassword = new SimpleStringProperty("");
    private final StringProperty rePassword = new SimpleStringProperty("");
    private final Service service;

    public ForgotPasswordViewModel() {
        service = new Service();
        listQuestion.addAll(service.getAllQuestion());
    }

    public void forgotPasswordProcess(){
       try{
           String username = this.username.get();
           String answer = this.answer.get();
           Question question = this.question.get();
           String newPassword = this.newPassword.get();
           String rePassword = this.rePassword.get();

           if (username.isEmpty() || answer.isEmpty() || newPassword.isEmpty() || rePassword.isEmpty()) {
               message.set("Vui lòng điền đầy đủ thông tin!");
               return;
           }

           if (!newPassword.equals(rePassword)) {
               message.set("Mật khẩu mới và xác nhận mật khẩu không khớp!");
               return;
           }
           int questionId = service.getQuestionIdByContent(question.getQuestionContent());
           boolean result = service.userForgotPassword(username, questionId, answer);
           if (result) {
               message.set("Đặt lại mật khẩu thành công!");
           } else {
               message.set("Thông tin không chính xác hoặc tài khoản không tồn tại!");
           }
       } catch (Exception e) {
           e.printStackTrace();
       }
    }

    public StringProperty usernameProperty() {
        return username;
    }

    public StringProperty answerProperty() {
        return answer;
    }
    public StringProperty messageProperty() {
        return message;
    }
    public StringProperty newPasswordProperty() {
        return newPassword;
    }
    public StringProperty rePasswordProperty() {
        return rePassword;
    }
    public ObjectProperty<Question> questionProperty() {
        return question;
    }
}
