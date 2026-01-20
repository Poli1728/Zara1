package org.zara.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.zara.Model.*;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class OrdersController {

    @FXML
    private ListView<Order> ordersList;

    private final OrderDAO orderDAO = new OrderDAO();
    private final ObservableList<Order> orders = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        ordersList.setItems(orders);
        ordersList.setCellFactory(v -> new OrderCell());
        refresh();
    }

    @FXML
    private void onDeleteAllOrders() {
        if (!CurrentUser.isLoggedIn()) return;

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Sei sicuro di voler eliminare tutti gli ordini?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                orderDAO.deleteAllByUser(CurrentUser.getId());
                refresh();
            }
        });
    }

    public void refresh() {
        orders.clear();

        if (!CurrentUser.isLoggedIn()) return;

        orders.addAll(orderDAO.findAllByUser(CurrentUser.getId()));
    }

    private static class OrderCell extends ListCell<Order> {

        private final HBox root = new HBox(12);
        private final ImageView thumb = new ImageView();
        private final VBox center = new VBox(4);
        private final Label title = new Label();
        private final Label subtitle = new Label();
        private final VBox right = new VBox(6);
        private final Label total = new Label();
        private final Label badge = new Label();
        private final Region spacer = new Region();

        private final DateTimeFormatter fmt =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withLocale(Locale.ITALY);

        OrderCell() {
            setPadding(new Insets(6));

            thumb.setFitWidth(56);
            thumb.setFitHeight(56);
            thumb.setPreserveRatio(true);

            StackPane thumbWrap = new StackPane(thumb);
            thumbWrap.setMinWidth(64);
            thumbWrap.setPrefWidth(64);
            thumbWrap.setAlignment(Pos.CENTER);
            thumbWrap.setBackground(new Background(
                    new BackgroundFill(
                            javafx.scene.paint.Color.rgb(0, 0, 0, 0.03),
                            new CornerRadii(8),
                            Insets.EMPTY
                    )
            ));

            title.setStyle("-fx-font-weight:bold; -fx-font-size:13px;");
            subtitle.setStyle("-fx-text-fill:#6b7280;");
            center.getChildren().addAll(title, subtitle);

            total.setStyle("-fx-font-weight:bold;");
            right.setAlignment(Pos.CENTER_RIGHT);
            right.getChildren().addAll(total, badge);

            HBox.setHgrow(spacer, Priority.ALWAYS);

            root.setAlignment(Pos.CENTER_LEFT);
            root.getChildren().addAll(thumbWrap, center, spacer, right);
            root.setBorder(new Border(new BorderStroke(
                    javafx.scene.paint.Color.rgb(0, 0, 0, 0.08),
                    BorderStrokeStyle.SOLID,
                    new CornerRadii(10),
                    new BorderWidths(1)
            )));
            root.setBackground(new Background(
                    new BackgroundFill(
                            javafx.scene.paint.Color.WHITE,
                            new CornerRadii(10),
                            Insets.EMPTY
                    )
            ));
        }

        @Override
        protected void updateItem(Order o, boolean empty) {
            super.updateItem(o, empty);

            if (empty || o == null) {
                setGraphic(null);
                return;
            }

            String when = o.getCreatedAt()
                    .atZone(ZoneId.systemDefault())
                    .format(fmt);

            title.setText(o.getId() + " • " + when);

            StringBuilder sb = new StringBuilder();
            int max = Math.min(2, o.getItems().size());
            for (int i = 0; i < max; i++) {
                OrderItem it = o.getItems().get(i);
                if (i > 0) sb.append("  •  ");
                sb.append(it.getName()).append(" x").append(it.getQty());
                thumb.setImage(ImageBase64Codec.dataUrlToImage(it.getImageUrl()));
            }
            if (o.getItems().size() > 2) sb.append("  •  …");

            subtitle.setText(sb.toString());
            total.setText(String.format(Locale.ITALY, "€ %.2f", o.getTotal()));

            badge.setText(switch (o.getStatus()) {
                case PENDING -> "In attesa";
                case PAID -> "Pagato";
                case SHIPPED -> "Spedito";
                case DELIVERED -> "Consegnato";
                case CANCELLED -> "Cancellato";
            });

            badge.setStyle(badgeStyle(o.getStatus()));
            setGraphic(root);
        }

        private String badgeStyle(OrderStatus st) {
            String base =
                    "-fx-background-radius:999;" +
                            "-fx-padding:2 8;" +
                            "-fx-font-size:11px;" +
                            "-fx-font-weight:bold;" +
                            "-fx-text-fill:white;";

            return switch (st) {
                case PENDING -> base + "-fx-background-color:#f59e0b;";
                case PAID -> base + "-fx-background-color:#16a34a;";
                case SHIPPED -> base + "-fx-background-color:#2563eb;";
                case DELIVERED -> base + "-fx-background-color:#7c3aed;";
                case CANCELLED -> base + "-fx-background-color:#dc2626;";
            };
        }
    }
}
