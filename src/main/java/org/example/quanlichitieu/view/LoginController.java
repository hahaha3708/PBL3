package org.example.quanlichitieu.view;


import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.quanlichitieu.utils.SceneTransitionUtil;
import org.example.quanlichitieu.viewmodel.LoginViewModel;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {
    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblMessage;

    private LoginViewModel loginViewModel;
    private final String SUCCESS_MESSAGE = "Đăng nhập thành công";

    @FXML
    private void onLoginButtonClicked() {
        loginViewModel.loginProcess();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loginViewModel = new LoginViewModel();
        setUpBindings();
    }

    private void setUpBindings(){
        txtUsername.textProperty().bindBidirectional(loginViewModel.usernameProperty());
        txtPassword.textProperty().bindBidirectional(loginViewModel.passwordProperty());
        lblMessage.textProperty().bind(loginViewModel.messageProperty());
        loginViewModel.messageProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals(SUCCESS_MESSAGE)){
                Platform.runLater(this::showHomeView);
            }
            else{
                lblMessage.setStyle("-fx-text-fill: red;");
            }

        });
    }

    private void showHomeView() {
        Platform.runLater(() -> {
            try {
                   FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/HomeView.fxml"));
                   Parent root = loader.load();
                   Scene scene = txtUsername.getScene();
                   Stage stage = (Stage) scene.getWindow();
                   stage.setMaximized(true);
                   stage.setTitle("Ứng dụng quản lí chi tiêu");
                   SceneTransitionUtil.fadeTransition(stage, root);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    private void goToRegisterView(){
        Scene scene = txtUsername.getScene();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/RegisterView.fxml"));
            Parent root = loader.load();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void goToForgotPasswordView() {

        try {
            Scene scene = txtUsername.getScene();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/ForgotPasswordView.fxml"));
            Parent root = loader.load();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
