package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MaterialsCostModel implements CostModel {
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal wasteFactor;       // 0.10 = 10% extra material

    @Override
    public BigDecimal calculateEstimate() {
        return quantity.multiply(unitPrice)
            .multiply(BigDecimal.ONE.add(wasteFactor))
            .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return "";
    }
}