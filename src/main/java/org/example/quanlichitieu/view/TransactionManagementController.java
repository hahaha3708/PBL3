package org.example.quanlichitieu.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.Transaction;
import org.example.quanlichitieu.constant.TransactionType;
import org.example.quanlichitieu.viewmodel.TransactionManagementViewModel;
import org.kordamp.ikonli.javafx.FontIcon;
import org.example.quanlichitieu.session.UserSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class TransactionManagementController {
    @FXML
    private TableView<Transaction> tblListTransaction;
    @FXML
    private TableColumn<Transaction, Integer> colId;
    @FXML
    private TableColumn<Transaction, String> colTransactionType;
    @FXML
    private TableColumn<Transaction, String> colDateTime;
    @FXML
    private TableColumn<Transaction, String> colAmount;
    @FXML
    private TableColumn<Transaction, String> colDescription;
    @FXML
    private TableColumn<Transaction, String> colUserId;
    @FXML
    private TableColumn<Transaction, String> colCategoryId;
    @FXML
    private TableColumn<Transaction, Void> colEdit;
    @FXML
    private TableColumn<Transaction, Void> colDel;
    @FXML
    private TextField txtSearch;
    @FXML
    private Label lblTotalRecords;

    private TransactionManagementViewModel viewModel;
    private ObservableList<Transaction> transactionList;

    @FXML
    public void initialize() {
        viewModel = new TransactionManagementViewModel();
        transactionList = FXCollections.observableArrayList();
        setupTableColumns();
        loadTransactionData();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        
        colCategoryId.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            String categoryName = viewModel.getCategoryName(transaction.getCategoryId());
            return new javafx.beans.property.SimpleStringProperty(categoryName);
        });

        colUserId.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            String userName = viewModel.getUserName(transaction.getUserId());
            return new javafx.beans.property.SimpleStringProperty(userName);
        });

        colDescription.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            String description = transaction.getDescription();
            if (description != null && description.startsWith("Chuyển tiền vào tiết kiệm:")) {
                String savingName = description.substring("Chuyển tiền vào tiết kiệm:".length()).trim();
                return new javafx.beans.property.SimpleStringProperty("Tiết kiệm " + savingName);
            }
            return new javafx.beans.property.SimpleStringProperty(description);
        });
        
        colDateTime.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            LocalDateTime dateTime = transaction.getDateTime();
            String formattedDateTime = dateTime != null ? dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
            return new javafx.beans.property.SimpleStringProperty(formattedDateTime);
        });

        colAmount.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            double amount = transaction.getAmount();
            String formattedAmount = String.format("%,.0f VNĐ", amount);
            return new javafx.beans.property.SimpleStringProperty(formattedAmount);
        });

        colTransactionType.setCellValueFactory(cellData -> {
            Transaction transaction = cellData.getValue();
            if (transaction == null) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
            TransactionType type = transaction.getTransactionType();
            return new javafx.beans.property.SimpleStringProperty(type != null ? type.toString() : "");
        });

        // Setup Edit button column
        colEdit.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button();
            {
                editButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                editButton.getStyleClass().add("button");
                editButton.setGraphic(new FontIcon("fas-edit"));
                editButton.setOnAction(event -> {
                    Transaction transaction = getTableView().getItems().get(getIndex());
                    openEditTransactionWindow(transaction);
                });
                if (!UserSession.getUserSessionInstance().isAdmin()) {
                    editButton.setDisable(true);
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editButton);
                }
            }
        });

        // Setup Delete button column
        colDel.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button();
            {
                deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                deleteButton.getStyleClass().add("button");
                deleteButton.setGraphic(new FontIcon("fas-trash"));
                deleteButton.setOnAction(event -> {
                    Transaction transaction = getTableView().getItems().get(getIndex());
                    deleteTransaction(transaction);
                });
                if (!UserSession.getUserSessionInstance().isAdmin()) {
                    deleteButton.setDisable(true);
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });
    }

    private void loadTransactionData() {
        viewModel.loadDataToList();
        transactionList.clear();
        transactionList.addAll(viewModel.getListTransactions());
        tblListTransaction.setItems(transactionList);
        lblTotalRecords.setText(viewModel.totalRecordsProperty().get());
    }

    @FXML
    private void onButtonAddClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateTransactionView.fxml"));
            Parent root = loader.load();
            CreateTransactionController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Thêm giao dịch mới");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadTransactionData();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ thêm giao dịch", Alert.AlertType.ERROR);
        }
    }

    private void openEditTransactionWindow(Transaction transaction) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateTransactionView.fxml"));
            Parent root = loader.load();
            CreateTransactionController controller = loader.getController();
            controller.setTransactionForEdit(transaction);

            Stage stage = new Stage();
            stage.setTitle("Chỉnh sửa giao dịch");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadTransactionData();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ chỉnh sửa giao dịch", Alert.AlertType.ERROR);
        }
    }

    private void deleteTransaction(Transaction transaction) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Xóa giao dịch");
        alert.setContentText("Bạn có chắc chắn muốn xóa giao dịch này?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            viewModel.deleteTransaction(transaction);
            loadTransactionData();
            showAlert("Thành công", "Đã xóa giao dịch thành công", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void onButtonRefreshClicked() {
        loadTransactionData();
    }

    @FXML
    private void onSearchButtonClicked() {
        viewModel.searchProcess();
        tblListTransaction.refresh();
    }

    @FXML
    private void onFilterIncomeClicked() {
        try {
            System.out.println("Filtering by INCOME");
            viewModel.filterByType("INCOME");
            tblListTransaction.setItems(viewModel.getListTransactions());
            tblListTransaction.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to filter income transactions", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onFilterExpenseClicked() {
        try {
            System.out.println("Filtering by EXPENSE");
            viewModel.filterByType("EXPENSE");
            tblListTransaction.setItems(viewModel.getListTransactions());
            tblListTransaction.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to filter expense transactions", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onResetFilterClicked() {
        try {
            System.out.println("Reset filter");
            viewModel.resetFilter();
            tblListTransaction.setItems(viewModel.getListTransactions());
            tblListTransaction.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to reset filter", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
