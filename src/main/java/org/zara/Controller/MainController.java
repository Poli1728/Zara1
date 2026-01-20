package org.zara.Controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.zara.Model.CurrentUser;
import org.zara.SceneHandler;

public class MainController {

    @FXML private AnchorPane anchor_views;
    @FXML private ImageView logo_imageView;
    @FXML private VBox menu_box;
    @FXML private AnchorPane root;
    @FXML private HBox root_hbox;

    private SplitPane split;
    private AnchorPane sidebarContainer;
    private AnchorPane contentRoot;


    private AnchorPane overlayDrawer;
    private StackPane backdrop;


    private Button btnToggleMenu;


    private boolean overlayMode = false;
    private double lastDividerPos = 0.22;
    private static final double BREAKPOINT = 900.0;

    @FXML
    public void initialize() {
        buildSplitLayout();
        buildMenuButtons();
        buildOverlayLayer();
        installResponsiveBehavior();

        SceneHandler.attach(contentRoot);


        navCatalogo();
    }


    private void buildSplitLayout() {
        split = new SplitPane();
        split.setOrientation(Orientation.HORIZONTAL);
        split.setDividerPositions(lastDividerPos);

        sidebarContainer = new AnchorPane();

        if (menu_box.getParent() != null) {
            ((Pane) menu_box.getParent()).getChildren().remove(menu_box);
        }
        AnchorPane.setTopAnchor(menu_box, 0.0);
        AnchorPane.setRightAnchor(menu_box, 0.0);
        AnchorPane.setBottomAnchor(menu_box, 0.0);
        AnchorPane.setLeftAnchor(menu_box, 0.0);
        menu_box.setMinWidth(160);
        menu_box.setPrefWidth(250);
        menu_box.setMaxWidth(400);
        sidebarContainer.getChildren().add(menu_box);

        contentRoot = new AnchorPane();
        if (anchor_views != null && anchor_views.getParent() == root) {
            root.getChildren().remove(anchor_views);
        }

        split.getItems().addAll(sidebarContainer, contentRoot);
        SplitPane.setResizableWithParent(sidebarContainer, Boolean.TRUE);
        SplitPane.setResizableWithParent(contentRoot, Boolean.TRUE);

        root.getChildren().clear();
        AnchorPane.setTopAnchor(split, 0.0);
        AnchorPane.setRightAnchor(split, 0.0);
        AnchorPane.setBottomAnchor(split, 0.0);
        AnchorPane.setLeftAnchor(split, 0.0);
        root.getChildren().add(split);
    }

    private void buildMenuButtons() {
        if (menu_box.getChildren().size() > 1) {
            menu_box.getChildren().remove(1, menu_box.getChildren().size());
        }

        HBox header = new HBox(8);
        header.setFillHeight(true);
        Label title = new Label("Menu");
        title.getStyleClass().add("sidebar-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button collapse = new Button("⟨");
        collapse.setTooltip(new Tooltip("Chiudi menu"));
        collapse.setOnAction(e -> onCollapseSidebar());
        header.getChildren().addAll(title, spacer, collapse);

        Separator sep1 = new Separator();

        VBox buttons = new VBox(6);
        buttons.setPadding(new Insets(10));

        if (CurrentUser.get().isAdmin()) {

            buttons.getChildren().addAll(
                    makeMenuButton("Catalogo", this::navCatalogo),
                    makeMenuButton("Carrello", this::navCarrello),
                    makeMenuButton("Ordini", this::navOrdini),
                    new Separator(),
                    makeMenuButton("Prodotti", this::navProdotti),
                    makeMenuButton("Dipendenti", this::navDipendenti),
                    new Separator(),
                    makeMenuButton("Esci", this::logout)
            );
        } else {
            buttons.getChildren().addAll(
                    makeMenuButton("Catalogo", this::navCatalogo),
                    makeMenuButton("Carrello", this::navCarrello),
                    makeMenuButton("Ordini", this::navOrdini),
                    new Separator(),
                    makeMenuButton("Esci", this::logout)
            );
        }

        ScrollPane scroller = new ScrollPane(buttons);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroller, Priority.ALWAYS);

        menu_box.getChildren().addAll(header, sep1, scroller);
    }

    private Button makeMenuButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("menu-btn");
        b.setOnAction(e -> action.run());
        return b;
    }

    private void buildOverlayLayer() {
        overlayDrawer = new AnchorPane();
        overlayDrawer.setVisible(false);
        overlayDrawer.setManaged(false);
        overlayDrawer.setPickOnBounds(false);

        backdrop = new StackPane();
        backdrop.getStyleClass().add("backdrop");
        backdrop.setOnMouseClicked(e -> closeOverlayIfOpen());
        AnchorPane.setTopAnchor(backdrop, 0.0);
        AnchorPane.setRightAnchor(backdrop, 0.0);
        AnchorPane.setBottomAnchor(backdrop, 0.0);
        AnchorPane.setLeftAnchor(backdrop, 0.0);

        overlayDrawer.getChildren().add(backdrop);
        root.getChildren().add(overlayDrawer);
        AnchorPane.setTopAnchor(overlayDrawer, 0.0);
        AnchorPane.setRightAnchor(overlayDrawer, 0.0);
        AnchorPane.setBottomAnchor(overlayDrawer, 0.0);
        AnchorPane.setLeftAnchor(overlayDrawer, 0.0);
    }



    private void installResponsiveBehavior() {
        root.widthProperty().addListener((obs, oldW, newW) -> {
            boolean shouldOverlay = newW.doubleValue() < BREAKPOINT;
            if (shouldOverlay != overlayMode) {
                setOverlayMode(shouldOverlay);
            }
        });

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener((o, ow, nw) -> {
                    boolean shouldOverlay = nw.doubleValue() < BREAKPOINT;
                    if (shouldOverlay != overlayMode) setOverlayMode(shouldOverlay);
                });
                boolean shouldOverlay = newScene.getWidth() < BREAKPOINT;
                setOverlayMode(shouldOverlay);
            }
        });
    }


    public void navCatalogo()   { SceneHandler.load("/fxml/Catalogo.fxml");    closeOverlayIfOpen(); }
    public void navCarrello()   { SceneHandler.load("/fxml/Cart.fxml");        closeOverlayIfOpen(); }
    public void navOrdini()     { SceneHandler.load("/fxml/Orders.fxml");      closeOverlayIfOpen(); }
    public void navProdotti()   { SceneHandler.load("/fxml/Prodotti.fxml");    closeOverlayIfOpen(); }
    public void navDipendenti() { SceneHandler.load("/fxml/Dipendenti.fxml");  closeOverlayIfOpen(); }
    public void logout()     {
        CurrentUser.clear();
        SceneHandler.clearCache();
        SceneHandler.detachContent();
        SceneHandler.showRoot("/fxml/Auth.fxml");
        closeOverlayIfOpen();
    }



    public void onCollapseSidebar() {
        if (overlayMode) closeOverlay();
        else {
            lastDividerPos = split.getDividerPositions()[0];
            split.setDividerPositions(0.0);
        }
    }


    public void closeOverlayIfOpen() {
        if (overlayMode && overlayDrawer.isVisible()) closeOverlay();
    }


    private void setOverlayMode(boolean useOverlay) {
        if (useOverlay == overlayMode) return;
        overlayMode = useOverlay;
        if (overlayMode) {
            if (menu_box.getParent() == sidebarContainer) {
                sidebarContainer.getChildren().remove(menu_box);
            }
            if (!overlayDrawer.getChildren().contains(menu_box)) {
                overlayDrawer.getChildren().add(menu_box);
            }
            AnchorPane.setTopAnchor(menu_box, 0.0);
            AnchorPane.setBottomAnchor(menu_box, 0.0);
            AnchorPane.setLeftAnchor(menu_box, 0.0);
            menu_box.setPrefWidth(280);

            if (!split.getItems().contains(contentRoot)) {
                split.getItems().add(contentRoot);
            }
            if (split.getItems().contains(sidebarContainer)) {
                split.getItems().remove(sidebarContainer);
            }
            split.setDividerPositions(0.0);

            overlayDrawer.setManaged(false);
            overlayDrawer.setVisible(false);
        } else {
            if (menu_box.getParent() == overlayDrawer) {
                overlayDrawer.getChildren().remove(menu_box);
            }
            if (!sidebarContainer.getChildren().contains(menu_box)) {
                sidebarContainer.getChildren().add(menu_box);
            }
            AnchorPane.setTopAnchor(menu_box, 0.0);
            AnchorPane.setRightAnchor(menu_box, 0.0);
            AnchorPane.setBottomAnchor(menu_box, 0.0);
            AnchorPane.setLeftAnchor(menu_box, 0.0);

            if (!split.getItems().contains(sidebarContainer)) {
                split.getItems().add(0, sidebarContainer);
            }
            if (!split.getItems().contains(contentRoot)) {
                split.getItems().add(contentRoot);
            }
            SplitPane.setResizableWithParent(contentRoot, Boolean.TRUE);
            split.setDividerPositions(lastDividerPos <= 0.05 ? 0.22 : lastDividerPos);

            overlayDrawer.setVisible(false);
            overlayDrawer.setManaged(false);
        }
    }

    private void openOverlay() {
        if (!overlayDrawer.getChildren().contains(menu_box)) {
            overlayDrawer.getChildren().add(menu_box);
        }
        overlayDrawer.setManaged(true);
        overlayDrawer.setVisible(true);

        double startX = -menu_box.getPrefWidth();
        menu_box.setTranslateX(startX);
        backdrop.setOpacity(0);

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(menu_box.translateXProperty(), startX),
                        new KeyValue(backdrop.opacityProperty(), 0)
                ),
                new KeyFrame(Duration.millis(220),
                        new KeyValue(menu_box.translateXProperty(), 0, Interpolator.EASE_BOTH),
                        new KeyValue(backdrop.opacityProperty(), 1, Interpolator.EASE_BOTH)
                )
        );
        tl.play();
    }

    private void closeOverlay() {
        double endX = -menu_box.getPrefWidth();
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(menu_box.translateXProperty(), 0),
                        new KeyValue(backdrop.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(180),
                        new KeyValue(menu_box.translateXProperty(), endX, Interpolator.EASE_BOTH),
                        new KeyValue(backdrop.opacityProperty(), 0, Interpolator.EASE_BOTH)
                )
        );
        tl.setOnFinished(e -> {
            overlayDrawer.setVisible(false);
            overlayDrawer.setManaged(false);
        });
        tl.play();
    }
}