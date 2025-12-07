package com.pluralsight.models;

public class InventoryItem {
    private int dealershipId;
    private String vin;

    public InventoryItem(int dealershipId, String vin) {
        this.dealershipId = dealershipId;
        this.vin = vin;
    }

    public InventoryItem() {
    }

    public int getDealershipId() {
        return dealershipId;
    }

    public void setDealershipId(int dealershipId) {
        this.dealershipId = dealershipId;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "dealershipId=" + dealershipId +
                ", vin='" + vin + '\'' +
                '}';
    }
}
