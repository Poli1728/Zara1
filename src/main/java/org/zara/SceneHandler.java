package org.zara;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class SceneHandler {

    private static final SceneHandler INSTANCE = new SceneHandler();

    private AnchorPane contentRoot;
    private Scene scene;
    private Stage stage;

    private final Map<String, Node> viewCache = new HashMap<>();
    private final Map<String, Parent> rootCache = new HashMap<>();


    private final Map<String, Object> controllerCache = new HashMap<>();

    private SceneHandler() {}


    public static void attach(AnchorPane root) {
        INSTANCE.contentRoot = root;
    }

    public static void attachScene(Scene scene) {
        INSTANCE.scene = scene;
    }

    public static void attachStage(Stage stage) {
        INSTANCE.stage = stage;
    }


    public static void showRoot(String fxmlPath) {
        INSTANCE.doShowRoot(fxmlPath);
    }

    public static void load(String fxmlPath) {
        INSTANCE.doLoad(fxmlPath);
    }

    public static Object getController(String fxmlPath) {
        return INSTANCE.controllerCache.get(fxmlPath);
    }

    public static void clearCache() {
        INSTANCE.viewCache.clear();
        INSTANCE.rootCache.clear();
        INSTANCE.controllerCache.clear();
    }

    public static void detachContent() {
        INSTANCE.contentRoot = null;
    }


    private void doShowRoot(String fxmlPath) {
        if (scene == null || stage == null) {
            throw new IllegalStateException(
                    "SceneHandler: Scene o Stage non impostati. Chiama attachScene() e attachStage() nello start()."
            );
        }

        Parent root = rootCache.get(fxmlPath);
        if (root == null) {
            try {
                FXMLLoader loader = new FXMLLoader(SceneHandler.class.getResource(fxmlPath));
                root = loader.load();

                rootCache.put(fxmlPath, root);
                controllerCache.put(fxmlPath, loader.getController());

            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        scene.setRoot(root);

        if (fxmlPath.contains("Auth")) {
            stage.setResizable(false);

            stage.setMinWidth(400);
            stage.setMinHeight(400);
            stage.setMaxWidth(400);
            stage.setMaxHeight(400);

            Platform.runLater(() -> {
                stage.setWidth(400);
                stage.setHeight(400);
                stage.centerOnScreen();
            });
        } else {
            stage.setResizable(true);
            stage.setMinWidth(1080);
            stage.setMinHeight(1080);
            stage.setMaxWidth(Double.MAX_VALUE);
            stage.setMaxHeight(Double.MAX_VALUE);

            Platform.runLater(stage::centerOnScreen);
        }
    }


    private void doLoad(String fxmlPath) {
        if (contentRoot == null) {
            throw new IllegalStateException(
                    "SceneHandler: contentRoot non impostato. Chiama SceneHandler.attach() dal MainController."
            );
        }

        Node view = viewCache.get(fxmlPath);

        if (view == null) {
            try {
                FXMLLoader loader = new FXMLLoader(SceneHandler.class.getResource(fxmlPath));
                if (loader.getLocation() == null) {
                    throw new IllegalArgumentException("FXML non trovato: " + fxmlPath);
                }

                view = loader.load();

                viewCache.put(fxmlPath, view);
                controllerCache.put(fxmlPath, loader.getController());

            } catch (IOException | IllegalArgumentException e) {
                e.printStackTrace();
                return;
            }
        }

        contentRoot.getChildren().setAll(view);
        AnchorPane.setTopAnchor(view, 0.0);
        AnchorPane.setRightAnchor(view, 0.0);
        AnchorPane.setBottomAnchor(view, 0.0);
        AnchorPane.setLeftAnchor(view, 0.0);
    }
}
