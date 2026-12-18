package io.lintel.model;

import java.math.BigDecimal;

public record VendorSpendLine(String vendorName, int taskCount, BigDecimal projectTotal) {}
