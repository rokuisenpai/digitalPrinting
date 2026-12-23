package com.joysistvi.printingapp.model;

import java.math.BigDecimal;

public class ServiceOption {
    private int id;
    private int serviceId;
    private String optionType;
    private String name;
    private BigDecimal addPrice;
    private BigDecimal addCost;
    private boolean archived;

    public ServiceOption() {
    }

    public ServiceOption(int id,
            int serviceId,
            String optionType,
            String name,
            BigDecimal addPrice,
            BigDecimal addCost,
            boolean archived) {
        this.id = id;
        this.serviceId = serviceId;
        this.optionType = optionType;
        this.name = name;
        this.addPrice = addPrice;
        this.addCost = addCost;
        this.archived = archived;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getOptionType() {
        return optionType;
    }

    public void setOptionType(String optionType) {
        this.optionType = optionType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAddPrice() {
        return addPrice;
    }

    public void setAddPrice(BigDecimal addPrice) {
        this.addPrice = addPrice;
    }

    public BigDecimal getAddCost() {
        return addCost;
    }

    public void setAddCost(BigDecimal addCost) {
        this.addCost = addCost;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
