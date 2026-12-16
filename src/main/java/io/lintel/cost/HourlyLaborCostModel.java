package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class HourlyLaborCostModel implements CostModel {
    private BigDecimal hourlyRate;
    private BigDecimal hours;

    @Override
    public BigDecimal calculateEstimate() {
        return hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return "";
    }
}
