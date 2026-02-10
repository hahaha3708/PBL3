package org.example.quanlichitieu.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.Getter;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.model.entity.Category;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.viewmodel.CreateTransactionViewModel;
import org.example.quanlichitieu.viewmodel.DashBoardViewModel;
import javafx.scene.control.Alert;
import org.example.quanlichitieu.session.UserSession;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.model.entity.Role;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ResourceBundle;

public class CreateTransactionController implements Initializable {
    @FXML
    private ComboBox<TransactionType> comboTransactionType;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField txtHour;
    @FXML
    private TextField txtMinute;
    @FXML
    private TextField txtSecond;
    @FXML
    private TextField txtAmount;
    @FXML
    private TextField txtDescription;
    @FXML
    private ComboBox<User> comboUserId;
    @FXML
    private ComboBox<Category> cbxCategoryId;

    private CreateTransactionViewModel createTransactionViewModel;
    @Getter
    private boolean transactionAdded = false;
    private Transaction transactionToEdit;

    public void setTransactionForEdit(Transaction transaction) {
        this.transactionToEdit = transaction;
        // Set the values from the transaction to edit
        comboTransactionType.setValue(transaction.getTransactionType());
        datePicker.setValue(transaction.getDateTime().toLocalDate());
        txtHour.setText(String.format("%02d", transaction.getDateTime().getHour()));
        txtMinute.setText(String.format("%02d", transaction.getDateTime().getMinute()));
        txtSecond.setText(String.format("%02d", transaction.getDateTime().getSecond()));
        txtAmount.setText(String.valueOf(transaction.getAmount()));
        txtDescription.setText(transaction.getDescription());
        comboUserId.setValue(createTransactionViewModel.getUsers().stream()
                .filter(u -> u.getUserId() == transaction.getUserId())
                .findFirst()
                .orElse(null));
        cbxCategoryId.setValue(createTransactionViewModel.getCategories().stream()
                .filter(c -> c.getCategoryId() == transaction.getCategoryId())
                .findFirst()
                .orElse(null));
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        createTransactionViewModel = new CreateTransactionViewModel();
        setUpBindings();
    }

    private void closeCurrentStage() {
        Scene currentScene = comboTransactionType.getScene();
        Stage currentStage = (Stage) currentScene.getWindow();
        currentStage.close();
    }
    @FXML
    private void onCancelButtonClicked() {
        closeCurrentStage();
    }

    @FXML
    public void onSaveButtonClicked() {
        try {
            // Kiểm tra quyền chi tiêu nếu là giao dịch chi
            if (comboTransactionType.getValue() == TransactionType.EXPENSE) {
                User currentUser = UserSession.getUserSessionInstance().getUser();
                Service service = new Service();
                Role role = service.getRoleById(currentUser.getRoleId());
                if (!role.isSpent()) {
                    showAlert("Lỗi", "Bạn không có quyền thực hiện giao dịch chi tiêu", Alert.AlertType.ERROR);
                    return;
                }
            }

            if (transactionToEdit != null) {
                // Cập nhật giao dịch hiện có
                transactionToEdit.setTransactionType(comboTransactionType.getValue());
                transactionToEdit.setDateTime(LocalDateTime.of(
                    datePicker.getValue(),
                    LocalTime.of(
                        Integer.parseInt(txtHour.getText()),
                        Integer.parseInt(txtMinute.getText()),
                        Integer.parseInt(txtSecond.getText())
                    )
                ));
                transactionToEdit.setAmount(Double.parseDouble(txtAmount.getText()));
                transactionToEdit.setDescription(txtDescription.getText());
                transactionToEdit.setUserId(comboUserId.getValue().getUserId());
                transactionToEdit.setCategoryId(cbxCategoryId.getValue().getCategoryId());
                createTransactionViewModel.updateTransaction(transactionToEdit);
                showAlert("Thành công", "Cập nhật giao dịch thành công!", Alert.AlertType.INFORMATION);
            } else {
                // Tạo giao dịch mới
                transactionAdded = createTransactionViewModel.createTransactionProcess();
                if (transactionAdded) {
                    showAlert("Thành công", "Thêm giao dịch mới thành công!", Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Lỗi", "Không thể thêm giao dịch mới", Alert.AlertType.ERROR);
                }
            }
            DashBoardViewModel.getInstance().refreshData(); // Refresh dashboard data
            closeCurrentStage();
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Vui lòng nhập đúng định dạng số", Alert.AlertType.ERROR);
        } catch (IllegalArgumentException e) {
            showAlert("Lỗi", e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void setUpBindings() {
        comboTransactionType.setItems(createTransactionViewModel.getTransactionTypes());
        comboTransactionType.valueProperty().bindBidirectional(createTransactionViewModel.transactionTypeProperty());
        datePicker.valueProperty().bindBidirectional(createTransactionViewModel.dateProperty());
        txtHour.textProperty().bindBidirectional(createTransactionViewModel.hourProperty());
        txtMinute.textProperty().bindBidirectional(createTransactionViewModel.minuteProperty());
        txtSecond.textProperty().bindBidirectional(createTransactionViewModel.secondProperty());
        txtAmount.textProperty().bindBidirectional(createTransactionViewModel.amountProperty());
        txtDescription.textProperty().bindBidirectional(createTransactionViewModel.descriptionProperty());
        comboUserId.setItems(createTransactionViewModel.getUsers());
        comboUserId.valueProperty().bindBidirectional(createTransactionViewModel.selectedUserProperty());
        comboUserId.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName());
                }
            }
        });
        comboUserId.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName());
                }
            }
        });
        cbxCategoryId.setItems(createTransactionViewModel.getCategories());
        cbxCategoryId.valueProperty().bindBidirectional(createTransactionViewModel.categoryIdProperty());
        cbxCategoryId.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getCategoryName());
                }
            }
        });
        cbxCategoryId.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getCategoryName());
                }
            }
        });
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
