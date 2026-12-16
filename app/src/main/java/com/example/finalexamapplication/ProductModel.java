package com.example.finalexamapplication;

public class ProductModel {

    private String productId;
    private String ownerId;
    private String productName;
    private int quantity;
    private double price;
    private String type;
    private String imageUrl;

    private double discountPercent;
    private String discountStartDate;
    private String discountEndDate;

    public ProductModel() {
        // Required empty constructor for Firestore
    }

    public ProductModel(String productId, String ownerId,
                        String productName, int quantity,
                        double price, String type,
                        String imageUrl, double discountPercent,
                        String discountStartDate,
                        String discountEndDate) {

        this.productId = productId;
        this.ownerId = ownerId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.type = type;
        this.imageUrl = imageUrl;
        this.discountPercent = discountPercent;
        this.discountStartDate = discountStartDate;
        this.discountEndDate = discountEndDate;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getProductName() { return productName; }
    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        this.price = price;
    }

    public String getType() { return type; }
    public void setType(String type) {
        this.type = type;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public String getDiscountStartDate() {
        return discountStartDate;
    }

    public void setDiscountStartDate(String date) {
        this.discountStartDate = date;
    }

    public String getDiscountEndDate() {
        return discountEndDate;
    }

    public void setDiscountEndDate(String date) {
        this.discountEndDate = date;
    }
}
