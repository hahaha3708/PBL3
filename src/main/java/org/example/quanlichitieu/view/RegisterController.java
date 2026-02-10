package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.viewmodel.RegisterViewModel;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {
    @FXML
    private TextField txtUserName;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtFullName;
    @FXML
    private TextField txtAnswer;
    @FXML
    private ComboBox<Question> cbxQuestion;
    @FXML
    private Label lblMassage;

    private RegisterViewModel registerViewModel;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        registerViewModel = new RegisterViewModel();
        setUpBindings();
        cbxQuestion.setItems(registerViewModel.getListQuestion());
        cbxQuestion.setCellFactory( listView -> new ListCell<>() {
            @Override
            protected void updateItem(Question item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getQuestionContent());
                }
            }
        });

        // Add phone number validation
        txtPhone.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtPhone.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (newValue.length() > 10) {
                txtPhone.setText(newValue.substring(0, 10));
            }
        });

        registerViewModel.messageProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("Đăng ký thành công")) {
                lblMassage.setStyle("-fx-text-fill: green;");
            } else {
                lblMassage.setStyle("-fx-text-fill: red;");
            }
        });

    }

    private void setUpBindings() {
        txtUserName.textProperty().bindBidirectional(registerViewModel.usernameProperty());
        txtPassword.textProperty().bindBidirectional(registerViewModel.passwordProperty());
        txtFullName.textProperty().bindBidirectional(registerViewModel.fullNameProperty());
        txtPhone.textProperty().bindBidirectional(registerViewModel.phoneNumberProperty());
        txtAnswer.textProperty().bindBidirectional(registerViewModel.answerProperty());
        cbxQuestion.valueProperty().bindBidirectional(registerViewModel.questionProperty());
        lblMassage.textProperty().bind(registerViewModel.messageProperty());
    }

    @FXML
    private void onRegisterButtonClicked() {
        registerViewModel.registerProcess();
    }
    @FXML
    private void goToLoginView(){
        Scene scene = txtUserName.getScene();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/LoginView.fxml"));
            Parent root = loader.load();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
