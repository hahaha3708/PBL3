package org.example.quanlichitieu.utils;

import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class SceneTransitionUtil {
    public static void fadeTransition(Stage stage, Parent newRoot) {
        Scene scene = stage.getScene();
        Parent currentRoot = scene.getRoot();

        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), currentRoot);
        fadeOut.setFromValue(0.1);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(e -> {
            scene.setRoot(newRoot);
            newRoot.setOpacity(0.0);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(100), newRoot);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    public static void changeScene(VBox currentVbox, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneTransitionUtil.class.getResource(fxmlPath));
            Node newContent = loader.load();
            currentVbox.getChildren().setAll(newContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
