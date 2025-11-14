package com.example.kyrsach.models;

import java.time.LocalDateTime;

public class Security {
    private int id;
    private String name;
    private String ticker;
    private int securityTypeId;
    private String issuer;
    private double currentPrice;
    private String currency;
    private Double dividendYield;
    private String maturityDate;
    private Double couponRate;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Security() {}

    public Security(int id, String name, String ticker, int securityTypeId, String issuer,
                    double currentPrice, String currency) {
        this.id = id;
        this.name = name;
        this.ticker = ticker;
        this.securityTypeId = securityTypeId;
        this.issuer = issuer;
        this.currentPrice = currentPrice;
        this.currency = currency;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public int getSecurityTypeId() { return securityTypeId; }
    public void setSecurityTypeId(int securityTypeId) { this.securityTypeId = securityTypeId; }

    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Double getDividendYield() { return dividendYield; }
    public void setDividendYield(Double dividendYield) { this.dividendYield = dividendYield; }

    public String getMaturityDate() { return maturityDate; }
    public void setMaturityDate(String maturityDate) { this.maturityDate = maturityDate; }

    public Double getCouponRate() { return couponRate; }
    public void setCouponRate(Double couponRate) { this.couponRate = couponRate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return name + " (" + ticker + ") - " + currentPrice + " " + currency;
    }
}