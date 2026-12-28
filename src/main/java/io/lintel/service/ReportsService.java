package io.lintel.service;

import io.lintel.authentication.SessionContext;
import io.lintel.model.Task;
import io.lintel.model.Vendor;
import io.lintel.model.VendorSpendLine;
import io.lintel.repository.TaskRepository;
import io.lintel.repository.VendorRepository;
import io.lintel.util.BarChartUtil;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportsService {

    private final VendorRepository vendorRepository;
    private final TaskRepository taskRepository;

    public ReportsService(VendorRepository vendorRepository, TaskRepository taskRepository) {
        this.vendorRepository = vendorRepository;
        this.taskRepository = taskRepository;
    }

    public void spendByVendor() {
        List<Vendor> vendors = vendorRepository.findByUserId(SessionContext.getUser().getId());
        List<VendorSpendLine> vendorSpendLines = new ArrayList<>();

        for(Vendor vendor : vendors) {
            BigDecimal projectTotal = taskRepository.findByVendorId(vendor.getId()).stream().map(Task::getProjectedCost).reduce(BigDecimal.ZERO, BigDecimal::add);
            int taskCount = taskRepository.findByVendorId(vendor.getId()).size();
            vendorSpendLines.add(new VendorSpendLine(vendor.getName(), taskCount, projectTotal));
        }

        if(!vendorSpendLines.isEmpty()) {
            BarChartUtil.Builder barChartBuilder = BarChartUtil.builder()
                    .title("SPEND BY VENDOR")
                    .valueFormat("%.1f");
            for(VendorSpendLine vsl : vendorSpendLines) {
                barChartBuilder.bar(vsl.vendorName(), vsl.taskCount(), InputHandler.formatAsMoney(vsl.projectTotal().doubleValue()) + " - Projected Total");
            }
            barChartBuilder.render();
        }
        else
        {
            System.out.println("There are either no vendors listed or vendors assigned to tasks.");
        }
    }

}
