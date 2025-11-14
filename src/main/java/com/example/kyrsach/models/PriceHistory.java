package com.example.kyrsach.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PriceHistory {
    private int id;
    private int securityId;
    private double price;
    private LocalDate date;
    private Long volume;
    private Double changePercent;
    private LocalDateTime createdAt;

    public PriceHistory() {}

    public PriceHistory(int id, int securityId, double price, LocalDate date) {
        this.id = id;
        this.securityId = securityId;
        this.price = price;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSecurityId() { return securityId; }
    public void setSecurityId(int securityId) { this.securityId = securityId; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Long getVolume() { return volume; }
    public void setVolume(Long volume) { this.volume = volume; }

    public Double getChangePercent() { return changePercent; }
    public void setChangePercent(Double changePercent) { this.changePercent = changePercent; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return date + ": " + price + " руб." + (changePercent != null ? " (" + changePercent + "%)" : "");
    }
}