package org.example.quanlichitieu.view;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.quanlichitieu.session.UserSession;
import org.example.quanlichitieu.utils.SceneTransitionUtil;
import org.example.quanlichitieu.viewmodel.HomeViewModel;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HomeController implements Initializable {

    @FXML
    private Label lblWelcome;
    @FXML
    private VBox vbxView;
    @FXML
    private HBox hBoxUser;
    @FXML
    private HBox hBoxRole;
    @FXML
    private HBox hBoxTransaction;
    @FXML
    private HBox hBoxSave;

    private HomeViewModel homeViewModel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        homeViewModel = new HomeViewModel();
        setUpBindings();
        Platform.runLater(this::addDashBoard);
    }

    private void setUpBindings() {
        lblWelcome.setText("Chào mừng trở lại, " + UserSession.getUserSessionInstance().getUser().getFullName());
        
        UserSession userSession = UserSession.getUserSessionInstance();
        boolean isAdmin = userSession.isAdmin();
        
        // Menu quản lý người dùng và vai trò chỉ dành cho admin
        hBoxUser.setManaged(isAdmin);
        hBoxUser.setVisible(isAdmin);
        hBoxRole.setManaged(isAdmin);
        hBoxRole.setVisible(isAdmin);
        
        // Menu giao dịch và tiết kiệm dành cho tất cả người dùng
        hBoxTransaction.setManaged(true);
        hBoxTransaction.setVisible(true);
        hBoxSave.setManaged(true);
        hBoxSave.setVisible(true);
    }

    @FXML
    private void onClickedDashBoardButton() {
        addDashBoard();
    }

    @FXML
    private void onClickedUserButton() {
        if (UserSession.getUserSessionInstance().isAdmin()) {
            SceneTransitionUtil.changeScene(vbxView, "/org/example/quanlichitieu/fxml/UserManagementView.fxml");
        }
    }

    @FXML
    private void onClickedRoleButton() {
        if (UserSession.getUserSessionInstance().isAdmin()) {
            SceneTransitionUtil.changeScene(vbxView, "/org/example/quanlichitieu/fxml/RoleManagementView.fxml");
        }
    }

    @FXML
    private void onClickedTransactionButton() {
        SceneTransitionUtil.changeScene(vbxView, "/org/example/quanlichitieu/fxml/TransactionManagementView.fxml");
    }

    @FXML
    private void onClickedSaveButton() {
        addSaveManagement();
    }

    @FXML
    private void onClickedProfileButton() {
        SceneTransitionUtil.changeScene(vbxView, "/org/example/quanlichitieu/fxml/Profile.fxml");
    }

    @FXML
    private void onClickedLogoutBtn() {
        UserSession.getUserSessionInstance().clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/LoginView.fxml"));
            Parent root = loader.load();
            Scene scene = vbxView.getScene();
            Stage stage = (Stage) scene.getWindow();
            stage.setMaximized(false);
            stage.setTitle("Đăng nhập");
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addDashBoard()  {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/DashBoardView.fxml"));
            Node dashboardContent = loader.load();
            org.example.quanlichitieu.viewmodel.DashBoardViewModel.getInstance().refreshData();
            vbxView.getChildren().setAll(dashboardContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addSaveManagement()  {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/SaveManagementView.fxml"));
            Node root = loader.load();
            SaveManagementController controller = loader.getController();
            if (controller != null) controller.onRefreshButtonClicked(null);
            vbxView.getChildren().setAll(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
