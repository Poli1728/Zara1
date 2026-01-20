package org.zara.Model;

public class Product {

    private Integer id;
    private String name;
    private String description;
    private double price;
    private String category;
    private String image_b64;
    private int available;

    public Product(String name, String description, double price,
                   String category, String image_b64, int available) {
        this(null, name, description, price, category, image_b64, available);
    }

    public Product(Integer id, String name, String description, double price,
                   String category, String image_b64, int available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.image_b64 = image_b64;
        this.available = available;
    }


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImage_b64() { return image_b64; }
    public void setImage_b64(String image_b64) { this.image_b64 = image_b64; }

    public int isAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", available=" + available +
                '}';
    }
}