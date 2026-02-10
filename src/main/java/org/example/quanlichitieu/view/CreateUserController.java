package org.example.quanlichitieu.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.Getter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.viewmodel.CreateUserViewModel;
import org.example.quanlichitieu.session.UserSession;

import java.net.URL;
import java.util.ResourceBundle;

public class CreateUserController implements Initializable {
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField userNameField;
    @FXML
    private TextField passwordField;
    @FXML
    private TextField phoneField;
    @FXML
    private ComboBox<Role> roleComboBox;

    private CreateUserViewModel createUserViewModel;
    @Getter
    private boolean userAdded = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createUserViewModel = new CreateUserViewModel();
        setUpBindings();

        // Set visibility of roleComboBox based on current user's role
        if (!UserSession.getUserSessionInstance().isAdmin()) {
            roleComboBox.setVisible(false);
            roleComboBox.setManaged(false); // Remove from layout
            // Find USER_BRONZE role from the list
            Role defaultRole = createUserViewModel.getRoles().stream()
                .filter(role -> role.getRoleName().equals("USER_BRONZE"))
                .findFirst()
                .orElse(createUserViewModel.getRoles().get(0));
            createUserViewModel.selectedRoleProperty().set(defaultRole);
        } else {
            // Nếu là admin, hiển thị tất cả các vai trò
            roleComboBox.setItems(createUserViewModel.getRoles());
            // Find USER_BRONZE role from the list
            Role defaultRole = createUserViewModel.getRoles().stream()
                .filter(role -> role.getRoleName().equals("USER_BRONZE"))
                .findFirst()
                .orElse(createUserViewModel.getRoles().get(0));
            roleComboBox.setValue(defaultRole);
        }

        // Add phone number validation
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                phoneField.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (newValue.length() > 10) {
                phoneField.setText(newValue.substring(0, 10));
            }
        });
    }

    private void closeCurrentStage() {
        Scene currentScene = roleComboBox.getScene();
        Stage currentStage = (Stage) currentScene.getWindow();
        currentStage.close();
    }

    public void handleCancel(ActionEvent actionEvent) {
        closeCurrentStage();
    }

    public void handleSave(ActionEvent actionEvent) {
        try {
            // Kiểm tra các trường bắt buộc
            if (fullNameField.getText().trim().isEmpty()) {
                showAlert("Lỗi", "Vui lòng nhập họ và tên", Alert.AlertType.ERROR);
                return;
            }
            if (userNameField.getText().trim().isEmpty()) {
                showAlert("Lỗi", "Vui lòng nhập tên đăng nhập", Alert.AlertType.ERROR);
                return;
            }
            if (passwordField.getText().trim().isEmpty()) {
                showAlert("Lỗi", "Vui lòng nhập mật khẩu", Alert.AlertType.ERROR);
                return;
            }
            if (phoneField.getText().trim().isEmpty()) {
                showAlert("Lỗi", "Vui lòng nhập số điện thoại", Alert.AlertType.ERROR);
                return;
            }

            // Kiểm tra số điện thoại hợp lệ
            if (!phoneField.getText().matches("\\d{10}")) {
                showAlert("Lỗi", "Số điện thoại phải có đúng 10 chữ số và chỉ chứa số!", Alert.AlertType.ERROR);
                return;
            }

            // Sử dụng role đã chọn từ ComboBox
            Role selectedRole = roleComboBox.getValue();
            selectedRole.setSpent(true);  // Mặc định cho phép chi
            selectedRole.setSave(true);   // Mặc định cho phép tiết kiệm

            userAdded = createUserViewModel.createUserProcess(selectedRole);
            if (userAdded) {
                showAlert("Thành công", "Thêm người dùng mới thành công!", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Lỗi", "Không thể thêm người dùng mới", Alert.AlertType.ERROR);
            }
            closeCurrentStage();
        } catch (IllegalArgumentException e) {
            showAlert("Lỗi", e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void setUpBindings() {
        fullNameField.textProperty().bindBidirectional(createUserViewModel.fullNameProperty());
        userNameField.textProperty().bindBidirectional(createUserViewModel.userNameProperty());
        passwordField.textProperty().bindBidirectional(createUserViewModel.passwordProperty());
        phoneField.textProperty().bindBidirectional(createUserViewModel.phoneNumberProperty());
        roleComboBox.setItems(createUserViewModel.getRoles());
        roleComboBox.valueProperty().bindBidirectional(createUserViewModel.selectedRoleProperty());
    }
}
