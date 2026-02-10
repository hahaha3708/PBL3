package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;

public class HomeViewModel {
    private final StringProperty message = new SimpleStringProperty();
    private final StringProperty fullName = new SimpleStringProperty();
    private final UserSession userAuthenticated;
    private final BooleanProperty isAdmin = new SimpleBooleanProperty(true);

    private final Service service;

    public HomeViewModel() {
        this.service = new Service();
        this.userAuthenticated = UserSession.getUserSessionInstance();
        this.fullName.set(userAuthenticated.getUser().getFullName());
        this.message.set("Chào mừng trở lại, " + userAuthenticated.getUser().getFullName() + "!");
        if (userAuthenticated.isUser()) {
            isAdmin.set(false);
        }
    }

    public void logoutProcess() {
        userAuthenticated.clearSession();
    }

    public StringProperty messageProperty() {
        return message;
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }
    public BooleanProperty isAdminProperty() {
        return isAdmin;
    }

}
