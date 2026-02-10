package org.example.quanlichitieu.view;

import javafx.beans.property.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.quanlichitieu.constant.PeriodTerm;
import org.example.quanlichitieu.model.entity.Save;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.viewmodel.SaveManagementViewModel;
import org.kordamp.ikonli.javafx.FontIcon;
import org.example.quanlichitieu.session.UserSession;
import org.example.quanlichitieu.model.service.Service;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.viewmodel.DashBoardViewModel;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.ListChangeListener;
import java.util.List;

public class SaveManagementController implements Initializable {
    @FXML
    private TableView<Save> tblListSave;
    @FXML
    private Label lblTotalRecords;
    @FXML
    private Label lblTotalAmount;
    @FXML
    private Button btnAdd;
    @FXML
    private TableColumn<Save, String> colSaveName;
    @FXML
    private TableColumn<Save, String> colCurrentAmount;
    @FXML
    private TableColumn<Save, String> colTargetAmount;
    @FXML
    private TableColumn<Save, String> colProgress;
    @FXML
    private TableColumn<Save, String> colTerm;
    @FXML
    private TableColumn<Save, Void> colAddMore;
    @FXML
    private TableColumn<Save, Void> colWithdraw;
    @FXML
    private TableColumn<Save, Void> colEdit;
    @FXML
    private TableColumn<Save, Void> colDelete;
    @FXML
    private TextField txtSearch;
    @FXML
    private Button btnWithdraw;

    private SaveManagementViewModel viewModel;
    private final Service service;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public SaveManagementController() {
        this.service = new Service();
    }

    @FXML
    public void onRefreshButtonClicked(ActionEvent actionEvent) {
        viewModel.refreshSavingList();
    }

    @FXML
    public void onSearchButtonClicked(ActionEvent actionEvent) {
        viewModel.keywordProperty().set(txtSearch.getText());
        viewModel.searchProcess();
    }

    @FXML
    public void onAddButtonClicked(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateSavingView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Thêm tiết kiệm mới");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            viewModel.refreshSavingList();
            DashBoardViewModel.getInstance().refreshData();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ thêm tiết kiệm", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onWithdrawButtonClicked(ActionEvent event) {
        Save selectedSave = tblListSave.getSelectionModel().getSelectedItem();
        if (selectedSave == null) {
            showAlert("Cảnh báo", "Vui lòng chọn khoản tiết kiệm cần rút", Alert.AlertType.WARNING);
            return;
        }
        showWithdrawDialog(selectedSave);
    }

    @FXML
    public void onDeleteButtonClicked() {
        Save selectedSave = tblListSave.getSelectionModel().getSelectedItem();
        if (selectedSave == null) {
            showAlert("Cảnh báo", "Vui lòng chọn khoản tiết kiệm cần xóa", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa khoản tiết kiệm này?");
        confirmAlert.setContentText("Hành động này không thể hoàn tác.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Nếu còn tiền trong tiết kiệm, hoàn về tổng tiền giao dịch
                double remainAmount = selectedSave.getAmount();
                if (remainAmount > 0) {
                    Transaction refundTransaction = new Transaction(
                        0, // transactionId (auto-generated)
                        TransactionType.INCOME,
                        LocalDateTime.now(),
                        remainAmount,
                        "Hoàn tiền từ tiết kiệm: " + selectedSave.getSavingName(),
                        UserSession.getUserSessionInstance().getUser().getUserId(),
                        1, // categoryId (cần điều chỉnh nếu có danh mục cụ thể cho hoàn tiền tiết kiệm)
                        UserSession.getUserSessionInstance().getUser().getFullName()
                    );
                    service.addTransaction(refundTransaction);
                }
                viewModel.deleteSave(selectedSave.getSaveId());
                viewModel.refreshSavingList();
                DashBoardViewModel.getInstance().refreshData();
                showAlert("Thành công", "Đã xóa khoản tiết kiệm thành công", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Lỗi", "Không thể xóa khoản tiết kiệm: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        viewModel = new SaveManagementViewModel();
        setUpTableColumns();
        
        // Cập nhật tổng số tiền mỗi khi danh sách thay đổi
        viewModel.getListSaves().addListener((ListChangeListener<Save>) change -> {
            updateTotalAmount();
        });
        
        // Tải dữ liệu ban đầu
        refreshData();
        
        // Thêm sự kiện tìm kiếm khi nhấn Enter
        txtSearch.setOnAction(event -> onSearchButtonClicked(event));
    }

    private void refreshData() {
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        List<Save> saves = service.getAllSavesForUser(userId);
        viewModel.getListSaves().setAll(saves);
        updateTotalAmount();
    }

    private void updateTotalAmount() {
        int userId = UserSession.getUserSessionInstance().getUser().getUserId();
        double totalAmount = service.getTotalSaveForUser(userId);
        lblTotalAmount.setText(String.format("Tổng số tiền tiết kiệm: %,.0f VNĐ", totalAmount));
        lblTotalRecords.setText(String.format("Tổng số: %d", viewModel.getListSaves().size()));
    }

    private void setUpTableColumns() {
        // Thiết lập cột tên khoản tiết kiệm
        colSaveName.setCellValueFactory(cellData -> {
            Save save = cellData.getValue();
            return new SimpleStringProperty(save.getSavingName());
        });

        // Thiết lập cột số tiền hiện có
        colCurrentAmount.setCellValueFactory(cellData -> {
            Save save = cellData.getValue();
            return new SimpleStringProperty(String.format("%,.0f VNĐ", save.getAmount()));
        });

        // Thiết lập cột số tiền mục tiêu
        colTargetAmount.setCellValueFactory(cellData -> {
            Save save = cellData.getValue();
            return new SimpleStringProperty(String.format("%,.0f VNĐ", save.getTargetAmount()));
        });

        // Thiết lập cột tiến độ
        colProgress.setCellValueFactory(cellData -> {
            Save save = cellData.getValue();
            double progress = (save.getAmount() / save.getTargetAmount()) * 100;
            return new SimpleStringProperty(String.format("%.1f%%", progress));
        });

        // Thiết lập cột kỳ hạn
        colTerm.setCellValueFactory(cellData -> {
            Save save = cellData.getValue();
            return new SimpleStringProperty(save.getPeriodTerm().getTermName());
        });

        // Thiết lập cột nạp thêm
        colAddMore.setCellFactory(col -> new TableCell<>() {
            private final Button addMoreButton = new Button("Nạp thêm");
            {
                addMoreButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                addMoreButton.setOnAction(event -> {
                    Save save = getTableView().getItems().get(getIndex());
                    showAddMoreDialog(save);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : addMoreButton);
            }
        });

        // Thiết lập cột rút tiền
        colWithdraw.setCellFactory(col -> new TableCell<>() {
            private final Button withdrawButton = new Button("Rút tiền");
            {
                withdrawButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                withdrawButton.setOnAction(event -> {
                    Save save = getTableView().getItems().get(getIndex());
                    showWithdrawDialog(save);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : withdrawButton);
            }
        });

        // Thiết lập cột chi tiết
        colEdit.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button("Chi tiết");
            {
                editButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                editButton.setOnAction(event -> {
                    Save save = getTableView().getItems().get(getIndex());
                    openEditWindow(save);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : editButton);
            }
        });

        // Thiết lập cột xóa
        colDelete.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("Xóa");
            {
                deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                deleteButton.setOnAction(event -> {
                    Save save = getTableView().getItems().get(getIndex());
                    deleteSave(save);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });

        // Gán dữ liệu cho bảng
        tblListSave.setItems(viewModel.getListSaves());
    }

    private void setUpBindings() {
        tblListSave.setItems(viewModel.getListSaves());
        viewModel.selectedValueProperty().bind(tblListSave.getSelectionModel().selectedItemProperty());
        lblTotalRecords.textProperty().bindBidirectional(viewModel.totalRecordsProperty());
        btnAdd.visibleProperty().bind(viewModel.visibleProperty());
    }

    private void showAddMoreDialog(Save save) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nạp thêm tiền");
        dialog.setHeaderText(null);
        dialog.setContentText("Nhập số tiền muốn nạp thêm:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showAlert("Lỗi", "Số tiền phải lớn hơn 0", Alert.AlertType.ERROR);
                    return;
                }
                
                double newAmount = save.getAmount() + amount;
                if (newAmount > save.getTargetAmount()) {
                    showAlert("Cảnh báo", "Số tiền nạp thêm vượt quá mục tiêu tiết kiệm. Tổng số tiền sẽ là: " + String.format("%,.0f VNĐ", newAmount), Alert.AlertType.WARNING);
                }

                save.setAmount(newAmount);
                viewModel.updateSave(save);

                // Tạo giao dịch chi tiêu tương ứng
                Transaction expenseTransaction = new Transaction(
                    0, // transactionId (auto-generated)
                    TransactionType.EXPENSE,
                    LocalDateTime.now(),
                    amount,
                    "Chuyển tiền vào tiết kiệm: " + save.getSavingName(),
                    UserSession.getUserSessionInstance().getUser().getUserId(),
                    1, // categoryId (cần điều chỉnh nếu có danh mục cụ thể cho tiết kiệm)
                    UserSession.getUserSessionInstance().getUser().getFullName()
                );
                service.addTransaction(expenseTransaction);

                DashBoardViewModel.getInstance().refreshData();
            } catch (NumberFormatException e) {
                showAlert("Lỗi", "Vui lòng nhập số tiền hợp lệ", Alert.AlertType.ERROR);
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Lỗi", "Không thể thêm tiền vào tiết kiệm: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    private void openEditWindow(Save save) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateSavingView.fxml"));
            Scene scene = new Scene(loader.load());
            CreateSavingController controller = loader.getController();
            controller.setEditingSave(save);
            Stage stage = new Stage();
            stage.setTitle("Chỉnh sửa tiết kiệm");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            viewModel.refreshSavingList();
            DashBoardViewModel.getInstance().refreshData();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ chỉnh sửa", Alert.AlertType.ERROR);
        }
    }

    private void deleteSave(Save save) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText(null);
        alert.setContentText("Bạn có chắc chắn muốn xóa khoản tiết kiệm này?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            // Hoàn tiền về tổng tiền giao dịch nếu còn tiền trong tiết kiệm
            double remainAmount = save.getAmount();
            if (remainAmount > 0) {
                Transaction refundTransaction = new Transaction(
                    0, // transactionId (auto-generated)
                    TransactionType.INCOME,
                    LocalDateTime.now(),
                    remainAmount,
                    "Hoàn tiền từ tiết kiệm: " + save.getSavingName(),
                    UserSession.getUserSessionInstance().getUser().getUserId(),
                    1, // categoryId (cần điều chỉnh nếu có danh mục phù hợp)
                    UserSession.getUserSessionInstance().getUser().getFullName()
                );
                service.addTransaction(refundTransaction);
            }
            viewModel.deleteSave(save.getSaveId());
            viewModel.refreshSavingList();
            DashBoardViewModel.getInstance().refreshData();
        }
    }

    private void showWithdrawDialog(Save selectedSave) {
        // Tạo dialog nhập số tiền rút
        Dialog<Double> dialog = new Dialog<>();
        dialog.setTitle("Rút tiền tiết kiệm");
        dialog.setHeaderText("Nhập số tiền muốn rút");

        // Thiết lập các nút
        ButtonType withdrawButtonType = new ButtonType("Rút tiền", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(withdrawButtonType, ButtonType.CANCEL);

        // Tạo layout cho dialog
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField amountField = new TextField();
        amountField.setPromptText("Nhập số tiền");
        Label currentAmountLabel = new Label(String.format("Số tiền hiện có: %,.0f VNĐ", selectedSave.getAmount()));

        grid.add(new Label("Số tiền muốn rút:"), 0, 0);
        grid.add(amountField, 1, 0);
        grid.add(currentAmountLabel, 0, 1, 2, 1);

        dialog.getDialogPane().setContent(grid);

        // Chuyển đổi kết quả thành số tiền
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == withdrawButtonType) {
                try {
                    return Double.parseDouble(amountField.getText());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        // Hiển thị dialog và xử lý kết quả
        Optional<Double> result = dialog.showAndWait();
        result.ifPresent(withdrawAmount -> {
            if (withdrawAmount <= 0) {
                showAlert("Lỗi", "Số tiền rút phải lớn hơn 0", Alert.AlertType.ERROR);
                return;
            }
            if (withdrawAmount > selectedSave.getAmount()) {
                showAlert("Lỗi", "Số tiền rút không được vượt quá số tiền hiện có", Alert.AlertType.ERROR);
                return;
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Xác nhận rút tiền");
            confirmAlert.setHeaderText("Xác nhận rút tiền tiết kiệm");
            confirmAlert.setContentText(String.format("Bạn có chắc chắn muốn rút %,.0f VNĐ từ khoản tiết kiệm này không?", withdrawAmount));

            Optional<ButtonType> confirmResult = confirmAlert.showAndWait();
            if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
                try {
                    // Create a new transaction for the withdrawal
                    Transaction transaction = new Transaction();
                    transaction.setAmount(withdrawAmount);
                    transaction.setDescription("Rút tiền từ khoản tiết kiệm: " + selectedSave.getSavingName());
                    transaction.setTransactionType(TransactionType.INCOME);
                    transaction.setUserId(UserSession.getUserSessionInstance().getUser().getUserId());
                    transaction.setCategoryId(1); // Assuming 1 is the ID for savings withdrawal category
                    transaction.setDateTime(LocalDateTime.now());

                    // Add the transaction
                    if (service.addTransaction(transaction)) {
                        // Update the saving amount
                        selectedSave.setAmount(selectedSave.getAmount() - withdrawAmount);
                        service.updateSaving(selectedSave);
                        
                        // Refresh the list
                        viewModel.refreshSavingList();
                        
                        // Refresh dashboard data
                        DashBoardViewModel.getInstance().refreshData();

                        showAlert("Thành công", "Đã rút tiền thành công", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Lỗi", "Không thể rút tiền", Alert.AlertType.ERROR);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Lỗi", "Không thể rút tiền: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
