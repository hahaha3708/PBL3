package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.viewmodel.RoleManagementViewModel;

public class CreateRoleController {
    @FXML
    private TextField txtRoleName;
    @FXML
    private TextField txtTransactionLimit;
    @FXML
    private CheckBox chkSave;
    @FXML
    private CheckBox chkSpent;
    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;

    private RoleManagementViewModel viewModel;
    private Role roleForEdit;

    @FXML
    public void initialize() {
        viewModel = new RoleManagementViewModel();
    }

    public void setRoleForEdit(Role role) {
        this.roleForEdit = role;
        if (role != null) {
            txtRoleName.setText(role.getRoleName());
            txtTransactionLimit.setText(String.valueOf(role.getMaxChiRole()));
            chkSave.setSelected(role.isSave());
            chkSpent.setSelected(role.isSpent());
        }
    }

    @FXML
    private void onSaveButtonClicked() {
        try {
            String roleName = txtRoleName.getText().trim();
            if (roleName.isEmpty()) {
                showAlert("Lỗi", "Vui lòng nhập tên vai trò", Alert.AlertType.ERROR);
                return;
            }

            double transactionLimit;
            try {
                transactionLimit = Double.parseDouble(txtTransactionLimit.getText().trim());
                if (transactionLimit <= 0) {
                    showAlert("Lỗi", "Giới hạn giao dịch phải lớn hơn 0", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Lỗi", "Vui lòng nhập đúng định dạng số", Alert.AlertType.ERROR);
                return;
            }

            if (roleForEdit != null) {
                // Cập nhật vai trò hiện có
                roleForEdit.setRoleName(roleName);
                roleForEdit.setMaxChiRole(transactionLimit);
                roleForEdit.setSave(chkSave.isSelected());
                roleForEdit.setSpent(chkSpent.isSelected());
                viewModel.editRole(roleForEdit);
                showAlert("Thành công", "Cập nhật vai trò thành công!", Alert.AlertType.INFORMATION);
            } else {
                // Tạo vai trò mới
                Role newRole = new Role();
                newRole.setRoleName(roleName);
                newRole.setMaxChiRole(transactionLimit);
                newRole.setSave(chkSave.isSelected());
                newRole.setSpent(chkSpent.isSelected());
                viewModel.addRole(newRole);
                showAlert("Thành công", "Thêm vai trò mới thành công!", Alert.AlertType.INFORMATION);
            }
            closeCurrentStage();
        } catch (Exception e) {
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onCancelButtonClicked() {
        closeCurrentStage();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void closeCurrentStage() {
        Stage stage = (Stage) btnSave.getScene().getWindow();
        stage.close();
    }
} 