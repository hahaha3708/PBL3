package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.Role;
import org.example.quanlichitieu.viewmodel.RoleManagementViewModel;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class RoleManagementController implements Initializable {
    @FXML
    private TableView<Role> tblListRole;
    @FXML
    private Label lblTotalRecords;
    @FXML
    private TextField txtSearch;
    @FXML
    private TableColumn<Role, Integer> colId;
    @FXML
    private TableColumn<Role, String> colName;
    @FXML
    private TableColumn<Role, Double> colTransactionLimit;
    @FXML
    private TableColumn<Role, Boolean> colAllowSaving;
    @FXML
    private TableColumn<Role, Boolean> colAllowSpending;
    @FXML
    private TableColumn<Role, Void> colEdit;
    @FXML
    private TableColumn<Role, Void> colDelete;

    private RoleManagementViewModel roleManagementViewModel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleManagementViewModel = new RoleManagementViewModel();
        setUpBindings();
        setUpTableColumns();
    }

    private void setUpBindings(){
        tblListRole.setItems(roleManagementViewModel.getListRoles());
        lblTotalRecords.textProperty().bind(roleManagementViewModel.totalRecordsProperty());
        txtSearch.textProperty().bindBidirectional(roleManagementViewModel.keywordProperty());
    }

    private void setUpTableColumns() {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getRoleId()).asObject());
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRoleName()));
        colTransactionLimit.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getMaxChiRole()).asObject());
        colTransactionLimit.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    DecimalFormatSymbols symbol = new DecimalFormatSymbols();
                    symbol.setDecimalSeparator('.');
                    DecimalFormat format = new DecimalFormat("#,###", symbol);
                    setText(format.format(item));
                }
            }
        });
        colAllowSaving.setCellValueFactory(cellData -> new SimpleBooleanProperty(cellData.getValue().isSave()).asObject());
        colAllowSaving.setCellFactory(column -> new TableCell<Role, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setText(null);
                    CheckBox checkBox = new CheckBox();
                    checkBox.setSelected(item);
                    checkBox.setDisable(true);
                    setGraphic(checkBox);
                    setAlignment(javafx.geometry.Pos.CENTER);
                }
            }
        });
        colAllowSpending.setCellValueFactory(cellData -> new SimpleBooleanProperty(cellData.getValue().isSpent()).asObject());
        colAllowSpending.setCellFactory(column -> new TableCell<Role, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setText(null);
                    CheckBox checkBox = new CheckBox();
                    checkBox.setSelected(item);
                    checkBox.setDisable(true);
                    setGraphic(checkBox);
                    setAlignment(javafx.geometry.Pos.CENTER);
                }
            }
        });
        colEdit.setCellFactory(param -> new TableCell<>() {
            final Button editButton;
            {
                final FontIcon editIcon = new FontIcon("fas-edit");
                editIcon.setIconSize(16);
                editIcon.setIconColor(javafx.scene.paint.Color.WHITE);
                editButton = new Button("Chỉnh sửa");
                editButton.setStyle("-fx-background-color: #4DA6FF; -fx-text-fill: white;");
                editButton.setGraphic(editIcon);
                editButton.setOnAction(event -> {
                    Role role = getTableRow().getItem();
                    if (role != null) {
                        openEditWindow(role);
                    }
                });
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

        colDelete.setCellFactory(param -> new TableCell<>() {
            final Button deleteButton;
            {
                final FontIcon deleteIcon = new FontIcon("fas-trash-alt");
                deleteIcon.setIconSize(16);
                deleteIcon.setIconColor(javafx.scene.paint.Color.WHITE);
                deleteButton = new Button("Xóa");
                deleteButton.setStyle("-fx-background-color: #FF5C5C; -fx-text-fill: white;");
                deleteButton.setGraphic(deleteIcon);
                deleteButton.setOnAction(event -> {
                    Role role = getTableRow().getItem();
                    if (role != null) {
                        confirmAndDeleteRole(role);
                    }
                });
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

    private void openEditWindow(Role role) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateRoleView.fxml"));
            Scene scene = new Scene(loader.load());
            CreateRoleController controller = loader.getController();
            controller.setRoleForEdit(role);
            Stage stage = new Stage();
            stage.setTitle("Chỉnh sửa vai trò");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refreshRoleList();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ chỉnh sửa vai trò", Alert.AlertType.ERROR);
        }
    }

    private void confirmAndDeleteRole(Role role) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Bạn có chắc chắn muốn xóa vai trò này không?");
        alert.setContentText("Vai trò: " + role.getRoleName() + " (ID: " + role.getRoleId() + ") sẽ bị xóa vĩnh viễn.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (roleManagementViewModel.deleteRole(role)) {
                showAlert("Thành công", "Vai trò đã được xóa thành công.", Alert.AlertType.INFORMATION);
                refreshRoleList();
            } else {
                showAlert("Lỗi", "Không thể xóa vai trò.", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void onButtonAddClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateRoleView.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Thêm vai trò mới");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refreshRoleList();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ thêm vai trò", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onSearchButtonClicked() {
        String searchText = txtSearch.getText().trim();
        if (searchText.isEmpty()) {
            refreshRoleList();
            return;
        }
        roleManagementViewModel.searchProcess();
    }

    private void refreshRoleList() {
        roleManagementViewModel.refreshRoleList();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
