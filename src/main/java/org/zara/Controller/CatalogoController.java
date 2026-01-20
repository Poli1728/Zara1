package org.zara.Controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.zara.Model.CartService;
import org.zara.Model.ImageBase64Codec;
import org.zara.Model.Product;
import org.zara.Model.ProductDAO;

import java.net.URL;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class CatalogoController {

    @FXML private BorderPane borderPane;
    @FXML private VBox toolbarRoot;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortCombo;
    @FXML private ToggleButton filterToggle;
    @FXML private ScrollPane scroller;
    @FXML private TilePane gridPlaceholder;
    @FXML private AnchorPane filtersOverlay;
    @FXML private Pagination pagination;

    private final ObservableList<ProductDTO> all = FXCollections.observableArrayList();
    private final ObservableList<ProductDTO> filtered = FXCollections.observableArrayList();

    private final IntegerProperty pageSize = new SimpleIntegerProperty(30);
    private final IntegerProperty columns = new SimpleIntegerProperty(4);

    private final CartService cart = CartService.getInstance();
    private final ProductDAO productDAO = new ProductDAO();

    private TilePane grid;
    private final Map<ProductDTO, Node> cardCache = new HashMap<>();

    private static final double MIN_CARD_W = 240;
    private static final double MIN_CARD_H = 320;

    @FXML
    public void initialize() {
        setupSort();
        setupGrid();
        setupFiltersOverlay();
        compactToolbarAndLayout();

        if (scroller.getContent() == null || scroller.getContent() != gridPlaceholder) {
            scroller.setContent(gridPlaceholder);
        }

        scroller.setFitToWidth(true);
        scroller.setFitToHeight(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.setPannable(true);
        scroller.setPadding(Insets.EMPTY);

        BorderPane.setMargin(scroller, Insets.EMPTY);
        borderPane.setCenter(scroller);
        if (borderPane.getLeft() instanceof Region l) { l.setMinWidth(0); l.setPrefWidth(0); l.setMaxWidth(0); }
        if (borderPane.getRight() instanceof Region r) { r.setMinWidth(0); r.setPrefWidth(0); r.setMaxWidth(0); }

        loadFromDb();

        searchField.textProperty().addListener((obs, o, n) -> applyFiltersAndRefresh());
        sortCombo.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> applyFiltersAndRefresh());

        borderPane.widthProperty().addListener((obs, oldW, newW) -> recomputeColumns(computeAvailableWidth()));
        borderPane.heightProperty().addListener((obs, oldH, newH) -> recomputeColumns(computeAvailableWidth()));
        borderPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                javafx.application.Platform.runLater(() -> {
                    borderPane.applyCss();
                    borderPane.layout();
                    enforceRegionHeights();
                    recomputeColumns(computeAvailableWidth());
                });
            }
        });

        recomputeColumns(computeAvailableWidth());

        applyFiltersAndRefresh();
        filterToggle.setOnAction(e -> toggleFilters());

        pagination.setPageFactory(index -> {
            renderPage(index);
            return new Pane();
        });
    }


    private void loadFromDb() {
        all.clear();
        cardCache.clear();

        List<ProductDAO.ProductSimple> products = productDAO.findAllProductsSimple();

        for (ProductDAO.ProductSimple p : products) {
            boolean isAvailable = p.stock() > 0;

            all.add(new ProductDTO(
                    p.id(),
                    safeStr(p.name()),
                    p.price(),
                    safeStr(p.category()),
                    List.of(),
                    List.of(),
                    p.imageB64(),
                    isAvailable
            ));
        }
    }

    private static String safeStr(String s) {
        return s == null ? "" : s;
    }


    private void setupSort() {
        sortCombo.setItems(FXCollections.observableArrayList(
                "Più rilevanti", "Prezzo: crescente", "Prezzo: decrescente", "Novità"
        ));
        sortCombo.getSelectionModel().selectFirst();
    }

    private void setupGrid() {
        this.grid = gridPlaceholder;
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(8, 12, 8, 12));
        grid.setPrefColumns(Math.max(2, columns.get()));
        grid.setAlignment(Pos.TOP_CENTER);
        grid.setTileAlignment(Pos.TOP_CENTER);
        grid.setPrefTileWidth(MIN_CARD_W);
        grid.setPrefTileHeight(MIN_CARD_H);
        grid.setMaxWidth(Double.MAX_VALUE);
        grid.setPrefWidth(Region.USE_COMPUTED_SIZE);
        grid.setPrefHeight(Region.USE_COMPUTED_SIZE);
    }

    private void setupFiltersOverlay() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));
        panel.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 16,0,0,4);");
        panel.setMaxWidth(240);

        Label title = new Label("Filtri");
        title.getStyleClass().add("title");

        CheckBox ckS = new CheckBox("Solo disponibili");
        CheckBox ckM = new CheckBox("Taglia M (libera)");
        CheckBox ckNeri = new CheckBox("Colore nero (libero)");

        Button apply = new Button("Applica");
        apply.setDefaultButton(true);
        apply.setOnAction(e -> {
            applyFiltersAndRefresh();
            filtersOverlay.setVisible(false);
            filtersOverlay.setManaged(false);
            filterToggle.setSelected(false);
        });

        panel.getChildren().addAll(title, new Separator(), ckS, ckM, ckNeri, new Separator(), apply);
        AnchorPane.setTopAnchor(panel, 8.0);
        AnchorPane.setRightAnchor(panel, 8.0);
        filtersOverlay.getChildren().setAll(panel);
    }

    private void toggleFilters() {
        boolean show = filterToggle.isSelected();
        filtersOverlay.setVisible(show);
        filtersOverlay.setManaged(show);
    }


    private void applyFiltersAndRefresh() {
        String q = Optional.ofNullable(searchField.getText()).orElse("")
                .trim().toLowerCase(Locale.ITALY);

        Predicate<ProductDTO> predicate = p ->
                q.isEmpty() ||
                        safeStr(p.name()).toLowerCase(Locale.ITALY).contains(q) ||
                        safeStr(p.category()).toLowerCase(Locale.ITALY).contains(q) ||
                        String.valueOf(p.id()).contains(q);

        List<ProductDTO> base = all.stream().filter(predicate).collect(Collectors.toList());

        String sort = sortCombo.getSelectionModel().getSelectedItem();
        if ("Prezzo: crescente".equals(sort)) {
            base.sort(Comparator.comparing(ProductDTO::price));
        } else if ("Prezzo: decrescente".equals(sort)) {
            base.sort(Comparator.comparing(ProductDTO::price).reversed());
        } else if ("Novità".equals(sort)) {
            Collections.reverse(base);
        }

        filtered.setAll(base);
        updatePagination();
        int current = Math.min(pagination.getCurrentPageIndex(), Math.max(0, pagination.getPageCount() - 1));
        pagination.setCurrentPageIndex(current);
        renderPage(current);
    }

    private void updatePagination() {
        int total = filtered.size();
        int pages = (int) Math.ceil(total / (double) pageSize.get());
        pagination.setPageCount(Math.max(pages, 1));
        pagination.setMaxPageIndicatorCount(5);
    }

    private void renderPage(int pageIndex) {
        int from = Math.max(0, pageIndex) * pageSize.get();
        int to = Math.min(filtered.size(), from + pageSize.get());
        List<Node> nodes = filtered.subList(from, to).stream()
                .map(this::getOrCreateCard)
                .collect(Collectors.toList());
        grid.getChildren().setAll(nodes);
        updateCardWidths();
    }

    private Node getOrCreateCard(ProductDTO p) {
        Node cached = cardCache.get(p);
        if (cached != null) return cached;

        Node created = buildCard(p);
        cardCache.put(p, created);
        return created;
    }

    private Node buildCard(ProductDTO p) {
        VBox card = new VBox(10);
        card.getStyleClass().add("product-card");
        card.setPadding(new Insets(10));
        card.setFillWidth(true);
        card.setPrefWidth(computeCardWidth());
        card.setMinWidth(MIN_CARD_W);
        card.setMinHeight(MIN_CARD_H);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("""
                -fx-background-color: -fx-background;
                -fx-background-radius: 8;
                -fx-border-color: rgba(0,0,0,0.06);
                -fx-border-radius: 8;
                """);

        ImageView iv = new ImageView();
        iv.setPreserveRatio(true);
        iv.setFitHeight(140);
        iv.setFitWidth(MIN_CARD_W - 24);

        iv.setImage(ImageBase64Codec.dataUrlToImage(p.imagePath()));


        HBox imageBox = new HBox(iv);
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setMinHeight(140);
        imageBox.setMaxWidth(Double.MAX_VALUE);

        HBox titleRow = new HBox(8);
        Label name = new Label(p.name());
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);

        Label price = new Label(NumberFormat.getCurrencyInstance(Locale.ITALY).format(p.price()));
        price.getStyleClass().add("price");
        titleRow.getChildren().addAll(name, price);


        ComboBox<String> sizeBox = new ComboBox<>(
                FXCollections.observableArrayList("S", "M", "L")
        );
        sizeBox.setPromptText("Taglia");
        sizeBox.setMaxWidth(Double.MAX_VALUE);

        Button addToCart = new Button("Aggiungi al carrello");
        addToCart.setMaxWidth(Double.MAX_VALUE);

        addToCart.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> normSize(getComboValue(sizeBox)).isBlank(),
                        sizeBox.valueProperty(),
                        sizeBox.getEditor().textProperty()
                )
        );

        addToCart.setOnAction(e -> {
            String p_size = normSize(getComboValue(sizeBox));
            if (p_size.isBlank()) return;

            cart.addToCart(p.id(), p.name(), p.price(), p_size, "", p.imagePath(), 1);

            addToCart.setText("Aggiunto ✔");
            addToCart.disableProperty().unbind();
            addToCart.setDisable(true);
        });

        card.getChildren().addAll(imageBox, titleRow, sizeBox, addToCart);
        return card;
    }


    private void recomputeColumns(double availableWidth) {
        availableWidth = computeAvailableWidth();
        if (availableWidth <= 0) return;

        double gap = grid.getHgap();
        double available = availableWidth - grid.getPadding().getLeft() - grid.getPadding().getRight();

        int capacity = (int) Math.floor((available + gap) / (MIN_CARD_W + gap));
        int newCols = capacity < 2 ? 1 : Math.min(4, Math.max(2, capacity));

        if (newCols != columns.get()) {
            columns.set(newCols);
            grid.setPrefColumns(newCols);
        }
        updateCardWidths();
    }

    private void updateCardWidths() {
        double w = computeCardWidth();
        for (Node n : grid.getChildren()) {
            if (n instanceof Region r) r.setPrefWidth(Math.max(MIN_CARD_W, w));
        }
    }

    private double computeCardWidth() {
        double viewportW = computeAvailableWidth();
        double padding = grid.getPadding().getLeft() + grid.getPadding().getRight();
        double totalGap = grid.getHgap() * Math.max(0, columns.get() - 1);
        double contentW = Math.max(0, viewportW - padding);
        double w = (contentW - totalGap) / Math.max(1, columns.get());
        return Math.max(MIN_CARD_W, w);
    }

    private double computeAvailableWidth() {
        if (scroller != null && scroller.getViewportBounds() != null) {
            double vp = scroller.getViewportBounds().getWidth();
            if (vp > 0) return vp;
        }
        if (borderPane == null) return 0;
        double w = borderPane.getWidth();
        Insets in = borderPane.getInsets() != null ? borderPane.getInsets() : Insets.EMPTY;
        double leftW = borderPane.getLeft() instanceof Region rL ? rL.getWidth() : 0;
        double rightW = borderPane.getRight() instanceof Region rR ? rR.getWidth() : 0;
        return Math.max(0, w - in.getLeft() - in.getRight() - leftW - rightW);
    }


    private void compactToolbarAndLayout() {
        if (toolbarRoot != null) {
            toolbarRoot.setSpacing(6);
            toolbarRoot.setPadding(new Insets(6, 6, 6, 6));
            toolbarRoot.setAlignment(Pos.CENTER_LEFT);
            toolbarRoot.setMinHeight(50);
            toolbarRoot.setMaxHeight(60);
        }

        if (toolbarRoot != null) {
            for (Node child : toolbarRoot.getChildren()) {
                if (child instanceof Separator sep) {
                    sep.setVisible(false);
                    sep.setManaged(false);
                }
            }
            toolbarRoot.setSpacing(4);
            toolbarRoot.setPadding(new Insets(4, 8, 4, 8));
            toolbarRoot.setMinHeight(44);
            toolbarRoot.setMaxHeight(52);
            toolbarRoot.setPrefHeight(44);
        }

        if (scroller != null) {
            scroller.setFitToWidth(true);
            scroller.setFitToHeight(true);
            scroller.setPadding(Insets.EMPTY);
            VBox.setVgrow(scroller, Priority.ALWAYS);
        }

        if (grid != null) {
            grid.setPadding(new Insets(8, 12, 12, 12));
        }
    }

    private void enforceRegionHeights() {
        if (borderPane.getTop() instanceof Region top) {
            double ph = top.prefHeight(-1);
            top.setMinHeight(ph);
            top.setPrefHeight(ph);
            top.setMaxHeight(ph);
            if (top instanceof VBox) ((VBox) top).setPadding(new Insets(2, 4, 2, 4));
        }
        if (borderPane.getBottom() instanceof Region bottom) {
            double ph = bottom.prefHeight(-1);
            bottom.setMinHeight(ph);
            bottom.setPrefHeight(ph);
            bottom.setMaxHeight(ph);
            bottom.setPadding(new Insets(2, 0, 2, 0));
        }
    }

    private static String getComboValue(ComboBox<String> cb) {
        if (cb == null) return "";
        String v = cb.getValue();
        if (v != null && !v.trim().isEmpty()) return v.trim();
        if (cb.getEditor() != null) {
            String t = cb.getEditor().getText();
            return t == null ? "" : t.trim();
        }
        return "";
    }

    private static String normSize(String s) {
        return s == null ? "" : s.trim().toUpperCase(Locale.ITALY);
    }

    private static String normColor(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ITALY);
    }

    public record ProductDTO(
            int id,
            String name,
            double price,
            String category,
            List<String> sizes,
            List<String> colors,
            String imagePath,
            boolean available
    ) {}
}