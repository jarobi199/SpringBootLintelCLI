package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MaterialsCostModel implements CostModel {
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal wasteFactor;

    public MaterialsCostModel() {
        //No argument constructor
    }

    public MaterialsCostModel(BigDecimal quantity, String unit, BigDecimal unitPrice, BigDecimal wasteFactor) {
        this.quantity = quantity;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.wasteFactor = wasteFactor;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getWasteFactor() {
        return wasteFactor;
    }

    public void setWasteFactor(BigDecimal wasteFactor) {
        this.wasteFactor = wasteFactor;
    }

    @Override
    public BigDecimal calculateEstimate() {
        return quantity.multiply(unitPrice)
            .multiply(BigDecimal.ONE.add(wasteFactor))
            .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        String qty = quantity.stripTrailingZeros().toPlainString();
        String waste = wasteFactor.movePointRight(2).stripTrailingZeros().toPlainString();
        return String.format("%s %s × $%,.2f + %s%% waste", qty, unit, unitPrice, waste);
    }

}