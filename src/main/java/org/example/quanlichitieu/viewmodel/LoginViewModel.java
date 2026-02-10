package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;

public class LoginViewModel {
    private final Service service;
    private final StringProperty username = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty message = new SimpleStringProperty("");

    public LoginViewModel(){
        service = new Service();
    }

    public StringProperty usernameProperty() {
        return username;
    }
    public StringProperty passwordProperty() {
        return password;
    }
    public StringProperty messageProperty(){
        return message;
    }

    public void loginProcess(){
        String username = this.username.get();
        String password = this.password.get();
        if (username.isEmpty() || password.isEmpty()) {
            message.set("Vui lòng nhập tên đăng nhập hoặc mật khẩu !");
            return;
        }
        boolean loginStatus = service.userLogin(username, password);
        if (loginStatus) {
            message.set("Đăng nhập thành công");
            User userAuthenticated = service.getUserAuthenticated(username);
            UserSession instance = UserSession.getUserSessionInstance();
            instance.setUser(userAuthenticated);
        } else {
            message.set("Tên đăng nhập hoặc mật khẩu không đúng");
        }
    }
}
