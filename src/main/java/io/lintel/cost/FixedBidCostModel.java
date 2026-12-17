package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FixedBidCostModel implements CostModel {
    private BigDecimal bidAmount;

    public FixedBidCostModel() {
        //No argument constructor
    }

    public FixedBidCostModel(BigDecimal bidAmount) {
        this.bidAmount = bidAmount;
    }

    public BigDecimal getBidAmount() {
        return bidAmount;
    }

    public void setBidAmount(BigDecimal bidAmount) {
        this.bidAmount = bidAmount;
    }

    @Override
    public BigDecimal calculateEstimate() {
        return bidAmount.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return String.format("Fixed bid $%,.2f", bidAmount);
    }

}