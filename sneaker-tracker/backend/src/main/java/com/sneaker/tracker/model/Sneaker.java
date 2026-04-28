package com.sneaker.tracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sneakers")
public class Sneaker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productName;
    private String brand;
    private Double price;
    private String color;
    private Double rating;
    private String website;
    @Column(length = 1000)
    private String productUrl;
    private LocalDateTime scrapedAt;

    public Sneaker() {}

    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public String getBrand() { return brand; }
    public Double getPrice() { return price; }
    public String getColor() { return color; }
    public Double getRating() { return rating; }
    public String getWebsite() { return website; }
    public String getProductUrl() { return productUrl; }
    public LocalDateTime getScrapedAt() { return scrapedAt; }

    public void setId(Long id) { this.id = id; }
    public void setProductName(String v) { this.productName = v; }
    public void setBrand(String v) { this.brand = v; }
    public void setPrice(Double v) { this.price = v; }
    public void setColor(String v) { this.color = v; }
    public void setRating(Double v) { this.rating = v; }
    public void setWebsite(String v) { this.website = v; }
    public void setProductUrl(String v) { this.productUrl = v; }
    public void setScrapedAt(LocalDateTime v) { this.scrapedAt = v; }
}
