package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.service.Service;

import java.util.List;

public class CreateUserViewModel {
    private final StringProperty fullName = new SimpleStringProperty();
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();
    private final StringProperty phoneNumber = new SimpleStringProperty();
    @Getter
    private final ObservableList<Role> roles = FXCollections.observableArrayList();
    private final ObjectProperty<Role> selectedRole = new SimpleObjectProperty<>();
    private final Service service;

    public CreateUserViewModel() {
        service = new Service();
        // Load roles from database
        List<Role> roleList = service.getAllRoles();
        roles.setAll(roleList);
        // Set default role to first role in the list
        if (!roleList.isEmpty()) {
            selectedRole.set(roleList.get(0));
        }
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }

    public StringProperty userNameProperty() {
        return username;
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public StringProperty phoneNumberProperty() {
        return phoneNumber;
    }

    public ObjectProperty<Role> selectedRoleProperty() {
        return selectedRole;
    }

    public boolean createUserProcess(Role role) {
        try {
            if (!phoneNumber.get().matches("\\d{10}")) {
                throw new IllegalArgumentException("Số điện thoại phải có đúng 10 chữ số và chỉ chứa số!");
            }
            User user = new User();
            user.setFullName(fullName.get());
            user.setUserName(username.get());
            user.setPassword(password.get());
            user.setPhone(phoneNumber.get());
            user.setRoleId(role.getRoleId());
            return service.addUser(user);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
