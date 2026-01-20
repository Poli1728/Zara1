package org.zara.Controller;

import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;
import org.zara.Model.CartItem;
import org.zara.Model.CartService;
import org.zara.Model.ImageBase64Codec;
import org.zara.SceneHandler;

import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;

public class CartController {

    @FXML private Label totalLabel;
    @FXML private Button buyNowBtn;
    @FXML private VBox cartList;

    private final CartService cart = CartService.getInstance();
    private final NumberFormat C = NumberFormat.getCurrencyInstance(Locale.ITALY);

    @FXML
    public void initialize() {
        totalLabel.textProperty().bind(
                Bindings.createStringBinding(
                        () -> "Totale: " + C.format(cart.getGrandTotal()),
                        cart.grandTotalProperty()
                )
        );

        buyNowBtn.disableProperty().bind(
                Bindings.isEmpty(cart.getItems())
        );
        buyNowBtn.setOnAction(e -> proceedToCheckout());

        renderList();
        cart.getItems().addListener((ListChangeListener<? super CartItem>) (obs) -> renderList());
        cart.grandTotalProperty().addListener((obs, o, n) -> {
        });
    }

    private void renderList() {
        if (cart.getItems().isEmpty()) {
            VBox empty = new VBox(10);
            empty.setPadding(new Insets(24));
            empty.setAlignment(javafx.geometry.Pos.CENTER);

            Label title = new Label("Il carrello è vuoto");
            title.setStyle("-fx-font-size:16px; -fx-font-weight:bold;");

            Button back = new Button("Torna al catalogo");
            back.setOnAction(e -> SceneHandler.load("/fxml/Catalogo.fxml"));

            empty.getChildren().addAll(title, back);
            cartList.getChildren().setAll(empty);
            return;
        }

        cartList.getChildren().setAll(
                cart.getItems().stream().map(this::buildRow).toList()
        );
    }

    private Node buildRow(CartItem item) {
        HBox row = new HBox(12);
        row.getStyleClass().add("cart-row");
        row.setPadding(new Insets(10));
        row.setBorder(new Border(new BorderStroke(
                javafx.scene.paint.Color.rgb(0,0,0,0.06),
                BorderStrokeStyle.SOLID, new CornerRadii(8), new BorderWidths(1))));
        row.setBackground(new Background(new BackgroundFill(
                javafx.scene.paint.Color.WHITE, new CornerRadii(8), Insets.EMPTY)));


        ImageView iv = new ImageView();
        iv.setFitWidth(80);
        iv.setFitHeight(80);
        iv.setPreserveRatio(true);

        iv.setImage(ImageBase64Codec.dataUrlToImage(item.getImageUrl()));


        VBox info = new VBox(4);
        Label name = new Label(item.getName());
        name.setStyle("-fx-font-weight: bold;");
        Label variant = new Label(item.getSize() + " • " + item.getColor());
        Label unit = new Label("€ " + String.format(Locale.ITALY, "%.2f", item.getUnitPrice()) + " /pz");
        info.getChildren().addAll(name, variant, unit);
        HBox.setHgrow(info, Priority.ALWAYS);


        HBox qtyBox = new HBox(6);
        Button minus = new Button("−");
        TextField qtyField = new TextField();
        qtyField.setPrefWidth(50);
        Button plus = new Button("+");
        qtyBox.getChildren().addAll(minus, qtyField, plus);

        TextFormatter<Integer> qtyFormatter = new TextFormatter<>(
                new IntegerStringConverter(),
                item.getQty(),
                change -> {
                    String nt = change.getControlNewText();
                    if (nt.isEmpty()) return change;
                    if (nt.matches("\\d{1,3}")) return change;
                    return null;
                }
        );
        qtyField.setTextFormatter(qtyFormatter);

        qtyFormatter.valueProperty().addListener((obs, oldVal, newVal) -> {
            int q = (newVal == null || newVal < 1) ? 1 : newVal;
            if (q != item.getQty()) {
                cart.updateQty(item.getKey(), q);
            }
        });

        item.qtyProperty().addListener((obs, oldVal, newVal) -> {
            int q = newVal == null ? 1 : newVal.intValue();
            if (!Integer.valueOf(q).equals(qtyFormatter.getValue())) {
                qtyFormatter.setValue(q);
            }
        });

        minus.setOnAction(e -> cart.updateQty(item.getKey(), Math.max(1, item.getQty() - 1)));
        plus.setOnAction(e -> cart.updateQty(item.getKey(), item.getQty() + 1));

        Label lineTotal = new Label();
        lineTotal.textProperty().bind(
                Bindings.createStringBinding(
                        () -> C.format(item.getUnitPrice() * item.qty()),
                        item.qtyProperty()
                )
        );


        Button remove = new Button("Rimuovi");
        remove.setOnAction(e -> cart.removeItem(item));

        VBox right = new VBox(6, lineTotal, remove);
        right.setMinWidth(100);

        row.getChildren().addAll(iv, info, qtyBox, right);
        return row;
    }

    private void proceedToCheckout() {
        buyNowBtn.setOnAction(e -> {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/CheckoutDialog.fxml"));
                javafx.scene.Parent root = loader.load();

                javafx.stage.Stage dialog = new javafx.stage.Stage();
                dialog.setTitle("Pagamento");
                dialog.initOwner(buyNowBtn.getScene().getWindow());
                dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
                dialog.setScene(new javafx.scene.Scene(root));
                dialog.setResizable(false);
                dialog.show();
            } catch (Exception ex) {
                ex.printStackTrace();
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, "Impossibile aprire il checkout").showAndWait();
            }
        });
    }
}