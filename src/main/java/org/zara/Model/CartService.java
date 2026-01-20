package org.zara.Model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class CartService {

    private static final CartService INSTANCE = new CartService();
    public static CartService getInstance() { return INSTANCE; }

    private final ObservableList<CartItem> items = FXCollections.observableArrayList();
    private final Map<String, CartItem> mapByKey = new HashMap<>();

    private final DoubleProperty grandTotal = new SimpleDoubleProperty(0.0);

    private CartService() {


        items.addListener((ListChangeListener<CartItem>) change -> {
            while (change.next()) {

                if (change.wasAdded()) {
                    for (CartItem item : change.getAddedSubList()) {
                        item.qtyProperty().addListener((obs, oldV, newV) -> recomputeGrandTotal());
                    }
                }

                if (change.wasRemoved()) {
                    recomputeGrandTotal();
                }
            }
        });
    }


    public ObservableList<CartItem> getItems() {
        return items;
    }

    public DoubleProperty grandTotalProperty() {
        return grandTotal;
    }


    public void addToCart(int productId, String name, double unitPrice,
                          String size, String color, String imageUrl, int qtyToAdd) {

        String key = CartItem.buildKey(productId, size, color);
        CartItem existing = mapByKey.get(key);

        if (existing != null) {
            existing.setQty(existing.getQty() + qtyToAdd);
        } else {
            CartItem newItem = new CartItem(
                    productId, name, unitPrice, size, color, imageUrl, qtyToAdd
            );
            items.add(newItem);
            mapByKey.put(key, newItem);
        }

        recomputeGrandTotal();
    }

    public void updateQty(String key, int newQty) {
        CartItem item = mapByKey.get(key);
        if (item == null) return;

        item.setQty(Math.max(1, newQty));
    }

    public void removeItem(CartItem item) {
        items.remove(item);
        mapByKey.remove(item.getKey());
        recomputeGrandTotal();
    }

    public void clear() {
        items.clear();
        mapByKey.clear();
        recomputeGrandTotal();
    }


    public double getSubtotal() {
        return items.stream()
                .mapToDouble(i -> i.getUnitPrice() * i.getQty())
                .sum();
    }

    public double getGrandTotal() {
        return getSubtotal();
    }

    private void recomputeGrandTotal() {
        grandTotal.set(getGrandTotal());
    }
}
