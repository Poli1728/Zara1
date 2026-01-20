package org.zara.Model;

public class OrderItem {

    private int id;
    private final String name;
    private final String size;
    private final String color;
    private final String imageUrl;
    private final double unitPrice;
    private final int qty;

    public OrderItem(int id, String name, double unitPrice,
                     String size, String color, String imageUrl, int qty) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.size = size;
        this.color = color;
        this.imageUrl = imageUrl;
        this.qty = qty;
    }

    public OrderItem(String name, double unitPrice,
                     String size, String color, String imageUrl, int qty) {
        this(0, name, unitPrice, size, color, imageUrl, qty);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public String getImageUrl() { return imageUrl; }
    public double getUnitPrice() { return unitPrice; }
    public int getQty() { return qty; }

    public double getLineTotal() { return unitPrice * qty; }
}