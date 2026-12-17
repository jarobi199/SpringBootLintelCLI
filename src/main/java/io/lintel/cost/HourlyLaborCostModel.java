package io.lintel.cost;

import io.lintel.interfaces.CostModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class HourlyLaborCostModel implements CostModel {
    private BigDecimal hourlyRate;
    private BigDecimal hours;

    public HourlyLaborCostModel() {
        //No argument constructor
    }

    public HourlyLaborCostModel(BigDecimal hourlyRate, BigDecimal hours) {
        this.hourlyRate = hourlyRate;
        this.hours = hours;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }

    @Override
    public BigDecimal calculateEstimate() {
        return hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() {
        return String.format("%s h × $%,.2f/h", hours.stripTrailingZeros().toPlainString(), hourlyRate);
    }
}
