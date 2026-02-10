package org.example.quanlichitieu;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/org/example/quanlichitieu/fxml/LoginView.fxml"));
            AnchorPane root = fxmlLoader.load();
            Scene scene = new Scene(root, 400, 600);
            stage.setTitle("Đăng nhập");
            stage.setScene(scene);
            stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}