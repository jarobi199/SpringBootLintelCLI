package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;

public class FixedBidCostModel implements CostModel {
    private BigDecimal bidAmount;

    @Override
    public BigDecimal calculateEstimate() {
        return bidAmount;
    }

    @Override
    public String describe() {
        return "";
    }

}