package com.example.kyrsach.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Investment {
    private int id;
    private int clientId;
    private int securityId;
    private double amount;
    private double quantity;
    private double purchasePrice;
    private LocalDate investmentDate;
    private Integer termMonths;
    private double expectedProfit;
    private double actualProfit;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Investment() {}

    public Investment(int id, int clientId, int securityId, double amount, double quantity,
                      double purchasePrice, LocalDate investmentDate) {
        this.id = id;
        this.clientId = clientId;
        this.securityId = securityId;
        this.amount = amount;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.investmentDate = investmentDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getSecurityId() { return securityId; }
    public void setSecurityId(int securityId) { this.securityId = securityId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }

    public LocalDate getInvestmentDate() { return investmentDate; }
    public void setInvestmentDate(LocalDate investmentDate) { this.investmentDate = investmentDate; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public double getExpectedProfit() { return expectedProfit; }
    public void setExpectedProfit(double expectedProfit) { this.expectedProfit = expectedProfit; }

    public double getActualProfit() { return actualProfit; }
    public void setActualProfit(double actualProfit) { this.actualProfit = actualProfit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Инвестиция #" + id + " - " + amount + " руб.";
    }
}