package org.zara;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.zara.Model.Database;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/fxml/Auth.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 400);
        SceneHandler.attachStage(stage);
        SceneHandler.attachScene(scene);
        stage.setTitle("Zara");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Database.close();
        System.out.println("[Main] Database chiuso.");
    }

    public static void main(String[] args) {
        launch();
    }
}