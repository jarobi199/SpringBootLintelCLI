package io.lintel.factory;

import io.lintel.cost.FixedBidCostModel;
import io.lintel.cost.HourlyLaborCostModel;
import io.lintel.cost.MaterialsCostModel;
import io.lintel.enums.CostModelType;
import io.lintel.interfaces.CostModel;
import io.lintel.util.InputHandler;

import java.math.BigDecimal;

public class CostModelFactory {

    public static CostModel create(CostModelType type) {
        return switch (type) {
            case FIXED_BID -> {
                System.out.println("Enter the bid amount:");
                yield new FixedBidCostModel(InputHandler.getBigDecimalInput());
            }
            case HOURLY_LABOR -> {
                System.out.println("Enter the hourly rate:");
                BigDecimal rate = InputHandler.getBigDecimalInput();
                System.out.println("Enter the estimated hours:");
                yield new HourlyLaborCostModel(rate, InputHandler.getBigDecimalInput());
            }
            case MATERIALS -> {
                System.out.println("Enter the quantity:");
                BigDecimal quantity = InputHandler.getBigDecimalInput();
                System.out.println("Enter the unit (sq ft, linear ft, gallons):");
                String unit = InputHandler.getStringInput();
                System.out.println("Enter the unit price:");
                BigDecimal unitPrice = InputHandler.getBigDecimalInput();
                System.out.println("Enter the waste percent (for example 10):");
                // 10 becomes 0.10
                BigDecimal wasteFactor = InputHandler.getBigDecimalInput().movePointLeft(2);
                yield new MaterialsCostModel(quantity, unit, unitPrice, wasteFactor);
            }
        };
    }

}
