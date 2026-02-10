package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import lombok.Getter;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.viewmodel.EditUserViewModel;
import java.net.URL;
import java.util.ResourceBundle;

public class EditUserViewController implements Initializable {
    @FXML
    private TextField txtFullName;
    @FXML
    private TextField txtUserName;
    @FXML
    private TextField txtPassword;
    @FXML
    private TextField txtPhone;
    @FXML
    private ComboBox<UserRole> cbxRole;

    private EditUserViewModel editUserViewModel;

    @Getter
    private boolean editResult = false;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        editUserViewModel = new EditUserViewModel();
        setUpBindings();
    }

    public void setUpUserForViewModel(User user){
        editUserViewModel.setEditUser(user);
        editUserViewModel.setUpData();
    }

    public void setUpBindings(){
        txtFullName.textProperty().bindBidirectional(editUserViewModel.fullNameProperty());
        txtUserName.textProperty().bindBidirectional(editUserViewModel.userNameProperty());
        txtPassword.textProperty().bindBidirectional(editUserViewModel.passwordProperty());
        txtPhone.textProperty().bindBidirectional(editUserViewModel.phoneNumberProperty());
        cbxRole.setItems(editUserViewModel.getRoles());
        cbxRole.valueProperty().bindBidirectional(editUserViewModel.selectedRole());
        cbxRole.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(UserRole item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getRoleName());
                }
            }
        });
        cbxRole.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(UserRole item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getRoleName());
                }
            }
        });
    }

    private void closeCurrentStage() {
        txtFullName.getScene().getWindow().hide();
    }
    @FXML
    private void onCancelButtonClicked(){
        closeCurrentStage();
    }

    @FXML
    private void onSaveButtonClicked() {
        try {
            editResult = editUserViewModel.editUserProcess();
            closeCurrentStage();
        } catch (IllegalArgumentException e) {
            showAlert("Lỗi", e.getMessage(), javafx.scene.control.Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage(), javafx.scene.control.Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, javafx.scene.control.Alert.AlertType type) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
