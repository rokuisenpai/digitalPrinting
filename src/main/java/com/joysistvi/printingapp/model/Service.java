package com.joysistvi.printingapp.model;

import java.math.BigDecimal;

public class Service {
    private int id;
    private String name;
    private BigDecimal basePrice;
    private BigDecimal baseCost;
    private boolean archived;

    public Service() {
    }

    public Service(int id,
            String name,
            BigDecimal basePrice,
            BigDecimal baseCost,
            boolean archived) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.baseCost = baseCost;
        this.archived = archived;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(BigDecimal baseCost) {
        this.baseCost = baseCost;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
