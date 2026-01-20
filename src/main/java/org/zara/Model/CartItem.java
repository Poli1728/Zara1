package org.zara.Model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class CartItem {

    private final int itemId;
    private final String key;
    private final String name;
    private final String size;
    private final String color;
    private final String imageUrl;
    private final double unitPrice;

    private final IntegerProperty qty = new SimpleIntegerProperty(1);

    public CartItem(int itemId, String key, String name, double unitPrice,
                    String size, String color, String imageUrl, int qty) {
        this.itemId = itemId;
        this.key = key;
        this.name = name;
        this.unitPrice = unitPrice;
        this.size = size;
        this.color = color;
        this.imageUrl = imageUrl;
        this.qty.set(qty);
    }

    public CartItem(int itemId, String name, double unitPrice,
                    String size, String color, String imageUrl, int qty) {
        this(itemId, buildKey(itemId, size, color), name, unitPrice, size, color, imageUrl, qty);
    }

    public static String buildKey(int itemId, String size, String color) {

        String safeSize = size == null ? "" : size;
        String safeColor = color == null ? "" : color;
        return itemId + "|" + safeSize + "|" + safeColor;
    }


    public int getItemId() { return itemId; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public String getImageUrl() { return imageUrl; }
    public double getUnitPrice() { return unitPrice; }


    public int qty() { return qty.get(); }
    public void setQty(int q) { qty.set(q); }
    public IntegerProperty qtyProperty() { return qty; }

    public int getQty() { return qty.get(); }
}