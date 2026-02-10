package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.Save;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.viewmodel.SaveManagementViewModel;
import org.example.quanlichitieu.constant.PeriodTerm;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.viewmodel.DashBoardViewModel;
import org.example.quanlichitieu.session.UserSession;
import org.example.quanlichitieu.model.service.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CreateSavingController {
    @FXML
    private TextField txtFullName;
    @FXML
    private TextField txtAmount;
    @FXML
    private TextField txtTargetAmount;
    @FXML
    private DatePicker dpDateTime;
    @FXML
    private ComboBox<PeriodTerm> cboPeriodTerm;
    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;

    private SaveManagementViewModel viewModel;
    private Save editingSave;
    private final Service service = new Service();

    @FXML
    public void initialize() {
        viewModel = new SaveManagementViewModel();
        cboPeriodTerm.getItems().addAll(PeriodTerm.values());
        dpDateTime.setValue(LocalDate.now());
        if (editingSave != null) {
            txtFullName.setText(editingSave.getSavingName());
            txtAmount.setText(String.valueOf(editingSave.getAmount()));
            txtTargetAmount.setText(String.valueOf(editingSave.getTargetAmount()));
            dpDateTime.setValue(editingSave.getDateTime().toLocalDate());
            cboPeriodTerm.setValue(editingSave.getPeriodTerm());
            btnSave.setText("Cập nhật");
        }
    }

    public void setEditingSave(Save save) {
        this.editingSave = save;
    }

    @FXML
    private void onSaveButtonClicked() {
        try {
            // Kiểm tra quyền tiết kiệm
            User currentUser = UserSession.getUserSessionInstance().getUser();
            Role role = service.getRoleById(currentUser.getRoleId());
            if (!role.isSave()) {
                showAlert("Lỗi", "Bạn không có quyền tạo mục tiết kiệm", Alert.AlertType.ERROR);
                return;
            }

            String fullName = txtFullName.getText().trim();
            if (fullName.isEmpty()) {
                showError("Vui lòng nhập họ tên");
                return;
            }

            double amount = Double.parseDouble(txtAmount.getText().trim());
            if (amount <= 0) {
                showError("Số tiền phải lớn hơn 0");
                return;
            }

            double targetAmount = Double.parseDouble(txtTargetAmount.getText().trim());
            if (targetAmount <= 0) {
                showError("Mục tiêu phải lớn hơn 0");
                return;
            }

            if (targetAmount < amount) {
                showError("Mục tiêu phải lớn hơn hoặc bằng số tiền gửi");
                return;
            }

            LocalDate date = dpDateTime.getValue();
            if (date == null) {
                showError("Vui lòng chọn ngày gửi");
                return;
            }

            PeriodTerm periodTerm = cboPeriodTerm.getValue();
            if (periodTerm == null) {
                showError("Vui lòng chọn kỳ hạn");
                return;
            }

            if (editingSave != null) {
                // Cập nhật khoản tiết kiệm hiện có
                editingSave.setSavingName(fullName);
                editingSave.setAmount(amount);
                editingSave.setTargetAmount(targetAmount);
                editingSave.setDateTime(LocalDateTime.of(date, LocalTime.MIN));
                editingSave.setPeriodTerm(periodTerm);
                viewModel.updateSave(editingSave);
                showAlert("Thành công", "Cập nhật khoản tiết kiệm thành công!", Alert.AlertType.INFORMATION);
            } else {
                // Tạo khoản tiết kiệm mới
                Save save = new Save();
                save.setSavingName(fullName);
                save.setAmount(amount);
                save.setTargetAmount(targetAmount);
                save.setDateTime(LocalDateTime.of(date, LocalTime.MIN));
                save.setPeriodTerm(periodTerm);
                save.setUserId(UserSession.getUserSessionInstance().getUser().getUserId());
                
                // Create expense transaction for the saving
                Transaction transaction = new Transaction();
                transaction.setAmount(amount);
                transaction.setDescription("Gửi tiết kiệm: " + fullName);
                transaction.setTransactionType(TransactionType.EXPENSE);
                transaction.setUserId(UserSession.getUserSessionInstance().getUser().getUserId());
                transaction.setCategoryId(1); // Assuming 1 is the ID for savings category
                transaction.setDateTime(LocalDateTime.now());

                // Add transaction first
                if (!service.addTransaction(transaction)) {
                    showError("Không thể tạo giao dịch tiết kiệm");
                    return;
                }

                // Then add saving
                viewModel.addSave(save);
                showAlert("Thành công", "Thêm khoản tiết kiệm mới thành công!", Alert.AlertType.INFORMATION);
            }
            DashBoardViewModel.getInstance().refreshData();
            closeCurrentStage();
        } catch (NumberFormatException e) {
            showError("Vui lòng nhập đúng định dạng số");
        } catch (Exception e) {
            showError("Có lỗi xảy ra: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelButtonClicked() {
        closeCurrentStage();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Lỗi");
        alert.setContentText(message);
        alert.showAndWait();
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