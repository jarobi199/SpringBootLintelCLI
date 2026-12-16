package io.lintel.interfaces;

import java.math.BigDecimal;

public interface CostModel {
    BigDecimal calculateEstimate();
    String describe();                    // e.g. "30 linear ft × $180.00 + 5% waste"
}