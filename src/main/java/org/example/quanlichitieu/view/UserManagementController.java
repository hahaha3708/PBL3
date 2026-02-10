package org.example.quanlichitieu.view;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.User;
import org.example.quanlichitieu.viewmodel.UserManagementViewModel;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class UserManagementController implements Initializable {
    @FXML
    private TextField txtSearch;
    @FXML
    private TableView<User> tblListUser;
    @FXML
    private Label lblTotalRecords;
    @FXML
    private TableColumn<User, Integer> colId;
    @FXML
    private TableColumn<User, String> colFullName;
    @FXML
    private TableColumn<User, String> colUserName;
    @FXML
    private TableColumn<User, String> colPassword;
    @FXML
    private TableColumn<User, String> colPhoneNumber;
    @FXML
    private TableColumn<User, Integer> colRoleId;
    @FXML
    private TableColumn<User, Void> colEdit;
    @FXML
    private TableColumn<User, Void> colDelete;

    private UserManagementViewModel userManagementViewModel;

    @FXML
    private void onButtonAddClicked(){
        Platform.runLater(this::showAddUserView);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userManagementViewModel = new UserManagementViewModel();
        setUpBindings();
        setUpTableColumns();
    }

    private void setUpBindings(){
        tblListUser.setItems(userManagementViewModel.getListUsers());
        lblTotalRecords.textProperty().bind(userManagementViewModel.totalRecordsProperty());
        txtSearch.textProperty().bindBidirectional(userManagementViewModel.keywordProperty());
    }

    private void setUpTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUserName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        colPassword.setCellValueFactory( new PropertyValueFactory<>("password"));
        colPhoneNumber.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colRoleId.setCellValueFactory(new PropertyValueFactory<>("roleId"));
        colEdit.setCellFactory(param -> new TableCell<>() {

            final Button editButton;
            {
                final FontIcon editIcon = new FontIcon("fas-edit"); // Choose an appropriate icon code
                editIcon.setIconSize(16);
                editIcon.setIconColor(javafx.scene.paint.Color.WHITE);
                editButton =new Button("Chỉnh sửa");
                editButton.setStyle("-fx-background-color: #4DA6FF; -fx-text-fill: white;");
                editButton.setGraphic(editIcon);
                editButton.setOnAction(event -> {
                    User user = getTableRow().getItem();
                    if (user != null) {
                        showEditUserView(user);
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
                final FontIcon deleteIcon = new FontIcon("fas-trash-alt"); // Choose an appropriate icon code
                deleteIcon.setIconSize(16);
                deleteIcon.setIconColor(javafx.scene.paint.Color.WHITE);
                deleteButton =new Button("Xóa");
                deleteButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
                deleteButton.setGraphic(deleteIcon);
                deleteButton.setOnAction(event ->
                {
                    User user = getTableRow().getItem();
                    if (user != null) {
                        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa người dùng này không?", ButtonType.YES, ButtonType.NO);
                        Optional<ButtonType> result = alert.showAndWait();
                        if (result.isPresent() && result.get() == ButtonType.YES) {
                            userManagementViewModel.deleteUser(user);
                            refreshUserList();
                        }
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

    private void showAddUserView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/CreateUserView.fxml"));
            Parent root = loader.load();
            CreateUserController controller = loader.getController();
            Scene scene = tblListUser.getScene();
            Stage dialogStage = new Stage();
            Stage primaryStage = (Stage) scene.getWindow();
            dialogStage.setTitle("Thêm Người Dùng Mới");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(new Scene(root));
            dialogStage.show();
            dialogStage.setOnHidden(e -> {
                if (controller.isUserAdded()) {
                    refreshUserList();
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể mở cửa sổ thêm người dùng", Alert.AlertType.ERROR);
        }
    }

    private void refreshUserList() {
        userManagementViewModel.refreshUserList();
    }

    private void showEditUserView(User user){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/EditUserView.fxml"));
            Parent root = loader.load();
            EditUserViewController controller = loader.getController();
            controller.setUpUserForViewModel(user);
            Scene scene = tblListUser.getScene();
            Stage dialogStage = new Stage();
            Stage primaryStage = (Stage) scene.getWindow();
            dialogStage.setTitle("Edit User");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(new Scene(root));
            dialogStage.show();
            dialogStage.setOnHidden(e -> {
                if (controller.isEditResult()) {
                    refreshUserList();
                }
            });
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    private void onButtonRefreshClicked(){
        userManagementViewModel.refreshUserList();
    }

    @FXML
    private void onSearchButtonClicked(){
        userManagementViewModel.searchProcess();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
