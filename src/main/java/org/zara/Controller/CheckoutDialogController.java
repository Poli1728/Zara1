package org.zara.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.zara.Model.CartItem;
import org.zara.Model.Order;
import org.zara.Model.OrderItem;
import org.zara.Model.OrderStatus;
import org.zara.SceneHandler;
import org.zara.Model.CartService;
import org.zara.Model.CurrentUser;
import org.zara.Model.OrderDAO;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CheckoutDialogController {

    @FXML private TextField fullNameField;
    @FXML private TextField addressField;
    @FXML private TextField cardField;
    @FXML private TextField expField;
    @FXML private PasswordField cvvField;
    @FXML private Button buyBtn;

    private final OrderDAO orderDAO = new OrderDAO();

    @FXML
    public void initialize() {
        double total = CartService.getInstance().getGrandTotal();
        buyBtn.setText(String.format(Locale.ITALY, "€ %.2f • Acquista ora", total));
        buyBtn.setOnAction(e -> onBuy());
    }

    private void onBuy() {


        if (isBlank(fullNameField) || isBlank(addressField) ||
                isBlank(cardField) || isBlank(expField) || isBlank(cvvField)) {
            alert("Compila tutti i campi");
            return;
        }

        if (!cardField.getText().replaceAll("\\s+", "").matches("\\d{13,19}")) {
            alert("Numero carta non valido");
            return;
        }

        if (!expField.getText().matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
            alert("Scadenza non valida (MM/YY)");
            return;
        }

        if (!cvvField.getText().matches("\\d{3,4}")) {
            alert("CVV non valido");
            return;
        }


        var cartService = CartService.getInstance();
        List<CartItem> cartItems = cartService.getItems();

        if (cartItems.isEmpty()) {
            alert("Il carrello è vuoto.");
            return;
        }

        List<OrderItem> items = new ArrayList<>();
        double subtotal = 0.0;

        for (CartItem c : cartItems) {
            OrderItem oi = new OrderItem(
                    c.getName(),
                    c.getUnitPrice(),
                    c.getSize(),
                    c.getColor(),
                    c.getImageUrl(),
                    c.getQty()
            );
            items.add(oi);
            subtotal += oi.getLineTotal();
        }

        double shipping = 0.0;
        double discount = 0.0;
        double total = subtotal + shipping - discount;

        Order order = new Order(
                CurrentUser.getId(),
                Instant.now(),
                OrderStatus.PAID,
                items,
                subtotal,
                shipping,
                discount,
                total,
                fullNameField.getText().trim(),
                addressField.getText().trim()
        );


        var productDAO = new org.zara.Model.ProductDAO();
        StringBuilder msg = new StringBuilder();

        for (CartItem c : cartItems) {
            if (!productDAO.isAvailable(c.getItemId(), c.getQty())) {
                msg.append("Prodotto \"")
                        .append(c.getName())
                        .append("\" non disponibile.\n");
            }
        }

        if (!msg.isEmpty()) {
            alert(msg.toString());
            return;
        }


        Order inserted = orderDAO.insert(order);
        if (inserted == null) {
            alert("Errore nel salvataggio dell'ordine.");
            return;
        }

        for (CartItem c : cartItems) {
            if (!productDAO.decreaseStock(c.getItemId(), c.getQty())) {
                alert("Errore aggiornamento magazzino per " + c.getName());
                return;
            }
        }


        cartService.clear();
        close();

        new Alert(
                Alert.AlertType.INFORMATION,
                "Ordine " + inserted.getId() + " confermato!"
        ).showAndWait();


        SceneHandler.load("/fxml/Orders.fxml");

        Object controller = SceneHandler.getController("/fxml/Orders.fxml");
        if (controller instanceof OrdersController ordersController) {
            ordersController.refresh();
        }
    }

    private boolean isBlank(TextField tf) {
        return tf.getText() == null || tf.getText().isBlank();
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }

    private void close() {
        Stage stage = (Stage) buyBtn.getScene().getWindow();
        stage.close();
    }
}
