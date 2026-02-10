package org.example.quanlichitieu.view;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import org.example.quanlichitieu.constant.UserRole;
import org.example.quanlichitieu.model.entity.Question;
import org.example.quanlichitieu.viewmodel.UserProfileViewModel;

import java.net.URL;
import java.util.ResourceBundle;

public class UserProfileController implements Initializable {
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField userNameField;
    @FXML
    private Label lblFullName;
    @FXML
    private TextField phoneField;
    @FXML
    private ComboBox<UserRole> roleComboBox;
    @FXML
    private ImageView avatarView;
    @FXML
    private Label lblRole;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField rePasswordField;
    @FXML
    private PasswordField securityPasswordField;
    @FXML
    private ComboBox<Question> securityQuestionComboBox;
    @FXML
    private TextField securityAnswerField;
    
    private UserProfileViewModel userProfileViewModel;
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userProfileViewModel = new UserProfileViewModel();
        Circle circle = new Circle( 50,50, 50);
        avatarView.setClip(circle);
        setUpBindings();
        loadSecurityQuestions();
    }

    private void setUpBindings() {
        fullNameField.textProperty().bindBidirectional(userProfileViewModel.fullNameProperty());
        userNameField.textProperty().bindBidirectional(userProfileViewModel.userNameProperty());
        phoneField.textProperty().bindBidirectional(userProfileViewModel.phoneProperty());
        lblFullName.textProperty().bind(userProfileViewModel.fullNameProperty());
        passwordField.textProperty().bindBidirectional(userProfileViewModel.passwordProperty());
        newPasswordField.textProperty().bindBidirectional(userProfileViewModel.newPasswordProperty());
        rePasswordField.textProperty().bindBidirectional(userProfileViewModel.rePasswordProperty());
        roleComboBox.setItems(userProfileViewModel.getRoles());
        roleComboBox.valueProperty().bindBidirectional(userProfileViewModel.selectedRoleProperty());
        roleComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(UserRole item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getRoleName());
                    setAlignment(Pos.CENTER);
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        roleComboBox.visibleProperty().bind(userProfileViewModel.comboBoxVisibleProperty());
        lblRole.visibleProperty().bind(userProfileViewModel.comboBoxVisibleProperty());
    }

    private void loadSecurityQuestions() {
        securityQuestionComboBox.setItems(userProfileViewModel.getSecurityQuestions());
    }

    @FXML
    private void onSaveButtonClicked() {
        if(userProfileViewModel.updateProfile())
        {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Cập nhật thông tin thành công !", ButtonType.OK);
            alert.setHeaderText("Thông báo");
            alert.showAndWait();
        }
    }
    @FXML
    private void onChangePasswordButtonClicked(ActionEvent actionEvent) {
        if (userProfileViewModel.changePassword()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Đổi mật khẩu thành công !", ButtonType.OK);
            alert.setHeaderText("Thông báo");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Đổi mật khẩu thất bại !", ButtonType.OK);
            alert.setHeaderText("Thông báo");
            alert.showAndWait();
        }
    }

    @FXML
    private void onChangeSecurityQuestionButtonClicked(ActionEvent event) {
        String currentPassword = securityPasswordField.getText();
        Question selectedQuestion = securityQuestionComboBox.getValue();
        String answer = securityAnswerField.getText();

        if (currentPassword.isEmpty() || selectedQuestion == null || answer.isEmpty()) {
            showAlert("Lỗi", "Vui lòng điền đầy đủ thông tin", Alert.AlertType.ERROR);
            return;
        }

        if (userProfileViewModel.changeSecurityQuestion(currentPassword, selectedQuestion, answer)) {
            showAlert("Thành công", "Đã thay đổi câu hỏi bảo mật thành công", Alert.AlertType.INFORMATION);
            clearSecurityFields();
        } else {
            showAlert("Lỗi", "Mật khẩu không đúng hoặc có lỗi xảy ra", Alert.AlertType.ERROR);
        }
    }

    private void clearSecurityFields() {
        securityPasswordField.clear();
        securityQuestionComboBox.setValue(null);
        securityAnswerField.clear();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
