package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.Setter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.Service;

public class EditUserViewModel {
    private final StringProperty  fullName = new SimpleStringProperty("");
    private final StringProperty userName = new SimpleStringProperty("");
    private final StringProperty password = new SimpleStringProperty("");
    private final StringProperty phoneNumber = new SimpleStringProperty("");
    private final ObjectProperty<UserRole> selectedRole = new SimpleObjectProperty<>();

    @Getter
    private final ObservableList<UserRole> roles = FXCollections.observableArrayList();

    @Setter
    private User editUser;

    private final Service service;

    public EditUserViewModel() {
        service = new Service();
        roles.setAll(UserRole.values());
    }

    public void setUpData(){
        fullName.set(editUser.getFullName());
        userName.set(editUser.getUserName());
        password.set(editUser.getPassword());
        phoneNumber.set(editUser.getPhone());
        UserRole userRole;
        for (UserRole role : roles) {
            if (role.getId() == editUser.getRoleId()) {
                userRole = role;
                selectedRole.set(userRole);
                break;
            }
        }
    }

    public boolean editUserProcess(){
        String fullName = this.fullName.get();
        String userName = this.userName.get();
        String password = this.password.get();
        String phoneNumber = this.phoneNumber.get();
        if (!phoneNumber.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải có đúng 10 chữ số và chỉ chứa số!");
        }
        UserRole role = UserRole.valueOf(selectedRole.get().getRoleName());
        System.out.println("Selected Role: " + role.getId());
        User user = new User(editUser.getUserId(), fullName, userName, password, phoneNumber, role.getId());
        return service.updateUser(user);
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }
    public StringProperty userNameProperty() {
        return userName;
    }
    public StringProperty passwordProperty() {
        return password;
    }
    public StringProperty phoneNumberProperty() {
        return phoneNumber;
    }
    public ObjectProperty<UserRole> selectedRole() {
        return selectedRole;
    }

}
