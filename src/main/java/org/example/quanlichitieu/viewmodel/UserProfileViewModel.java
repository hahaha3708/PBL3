package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.session.UserSession;

public class UserProfileViewModel {
    private final StringProperty fullName = new SimpleStringProperty("");
    private final StringProperty userName = new SimpleStringProperty("");
    private final StringProperty phone = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty newPassword = new SimpleStringProperty("");
    private final StringProperty rePassword = new SimpleStringProperty("");
    private final ObjectProperty<UserRole> selectedRole = new SimpleObjectProperty<>();
    private final BooleanProperty comboBoxVisible = new SimpleBooleanProperty(false);

    @Getter
    private final ObservableList<UserRole> roles;
    private final ObservableList<Question> securityQuestions;

    private final Service service;
    private User user;

    public UserProfileViewModel() {
        this.service = new Service();
        this.roles = FXCollections.observableArrayList(UserRole.values());
        this.securityQuestions = FXCollections.observableArrayList(service.getAllQuestion());
        this.user = UserSession.getUserSessionInstance().getUser();
        setUpData();
    }

    private void setUpData() {
        fullName.set(user.getFullName());
        userName.set(user.getUserName());
        phone.set(user.getPhone());
        selectedRole.set(UserSession.getUserSessionInstance().getUserRole());

        if (UserSession.getUserSessionInstance().isAdmin()) {
            comboBoxVisible.set(true);
        } else {
            comboBoxVisible.set(false);
        }
    }
    public boolean updateProfile() {
        String fullName = this.fullName.get();
        String userName = this.userName.get();
        String phone = this.phone.get();
        String password = user.getPassword();
        int roleId = user.getRoleId() != 1 ? user.getRoleId() : selectedRole.get().getId();
        User updatedUser = new User(user.getUserId(), fullName, userName, password, phone, roleId);
        boolean result = service.updateUser(updatedUser);
        if (result) {
            refreshInformation();
            setUpData();
        }
        return result;
    }

    public void refreshInformation() {
        UserSession.getUserSessionInstance().setUser(service.getUserById(user.getUserId()));
        this.user = UserSession.getUserSessionInstance().getUser();
        setUpData();
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }
    public StringProperty userNameProperty() {
        return userName;
    }
    public StringProperty phoneProperty() {
        return phone;
    }
    public StringProperty passwordProperty() {
        return password;
    }
    public ObjectProperty<UserRole> selectedRoleProperty() {
        return selectedRole;
    }

    public BooleanProperty comboBoxVisibleProperty() {
        return comboBoxVisible;
    }
    public StringProperty newPasswordProperty() {
        return newPassword;
    }
    public StringProperty rePasswordProperty() {
        return rePassword;
    }

    public boolean changePassword() {
        if (newPassword.get().isEmpty() || rePassword.get().isEmpty()) {
            return false;
        }
        if (!newPassword.get().equals(rePassword.get())) {
            return false;
        }
        if (!password.get().equals(user.getPassword())) {
            return false;
        }
        boolean result =  service.changPassword(user.getUserId(), newPassword.get());
        if (result) {
            password.set("");
            newPassword.set("");
            rePassword.set("");
            refreshInformation();
        }
        return result;
    }

    public ObservableList<Question> getSecurityQuestions() {
        return securityQuestions;
    }

    public boolean changeSecurityQuestion(String currentPassword, Question question, String answer) {
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        if (!service.userLogin(UserSession.getUserSessionInstance().getUser().getUserName(), currentPassword)) {
            return false;
        }
        return service.updateSecurityQuestion(userId, question.getQuestionId(), answer);
    }
}
