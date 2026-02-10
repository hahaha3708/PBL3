package org.example.quanlichitieu.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.viewmodel.ForgotPasswordViewModel;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ForgotPasswordController implements Initializable{

    @FXML
    private ComboBox<Question> cbxQuestion;
    @FXML
    private PasswordField txtNewPassword;
    @FXML
    private PasswordField txtRePassword;
    @FXML
    private TextField txtUsername;
    @FXML
    private TextField txtAnswer;
    @FXML
    private Label lblMessage;

    private ForgotPasswordViewModel forgotPasswordViewModel;

    @FXML
    private void onConfirmButtonClicked() {
        forgotPasswordViewModel.forgotPasswordProcess();
    }

    private void setUpBindings() {
        txtUsername.textProperty().bindBidirectional(forgotPasswordViewModel.usernameProperty());
        txtNewPassword.textProperty().bindBidirectional(forgotPasswordViewModel.newPasswordProperty());
        txtRePassword.textProperty().bindBidirectional(forgotPasswordViewModel.rePasswordProperty());
        txtAnswer.textProperty().bindBidirectional(forgotPasswordViewModel.answerProperty());
        cbxQuestion.valueProperty().bindBidirectional(forgotPasswordViewModel.questionProperty());
        lblMessage.textProperty().bindBidirectional(forgotPasswordViewModel.messageProperty());


    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        forgotPasswordViewModel = new ForgotPasswordViewModel();
        this.setUpBindings();
        this.cbxQuestion.setItems(forgotPasswordViewModel.getListQuestion());
        this.cbxQuestion.setCellFactory(listView -> new ListCell<>() {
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
        this.cbxQuestion.setButtonCell(new ListCell<>() {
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

        forgotPasswordViewModel.messageProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("Đặt lại mật khẩu thành công")) {
                lblMessage.setStyle("-fx-text-fill: green;");
            } else {
                lblMessage.setStyle("-fx-text-fill: red;");
            }
        });
    }

    @FXML
    private void onLoginButtonClicked(ActionEvent actionEvent) {
        showLoginView();
    }

    private void showLoginView() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/quanlichitieu/fxml/LoginView.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) lblMessage.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}
