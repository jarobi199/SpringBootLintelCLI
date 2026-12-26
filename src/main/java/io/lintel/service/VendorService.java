package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.Trade;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.model.Vendor;
import io.lintel.repository.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final TaskRepository taskRepository;
    private final PhaseRepository phaseRepository;
    private final ProjectRepository projectRepository;

    public VendorService(VendorRepository vendorRepository, TaskRepository taskRepository, PhaseRepository phaseRepository, ProjectRepository projectRepository) {
        this.vendorRepository = vendorRepository;
        this.taskRepository = taskRepository;
        this.phaseRepository = phaseRepository;
        this.projectRepository = projectRepository;
    }

    public Vendor listAllVendorsAndSelect() {
        Vendor vendor = null;
        List<Vendor> vendors = vendorRepository.findByUserId(SessionContext.getUser().getId());

        if(!vendors.isEmpty()) {
            vendor = InputHandler.selectFromList(vendors,  "Please select a vendor:");
        }
        else
        {
            System.out.println("There are no vendors listed.");
        }

        return vendor;
    }

    public Vendor listNonRetiredVendorsAndSelect() {
        Vendor vendor = null;
        List<Vendor> vendors = vendorRepository.findByUserIdAndRetired(SessionContext.getUser().getId(), false);

        if(!vendors.isEmpty()) {
            vendor = InputHandler.selectFromList(vendors,  "Please select a vendor:");
        }
        else
        {
            System.out.println("There are no vendors listed.");
        }

        return vendor;
    }

    public void addVendor(String name, Trade trade, String phone, String email, String notes) {
        Vendor vendor = new Vendor(SessionContext.getUser().getId(), name, trade, phone, email, notes, false);
        vendorRepository.save(vendor);
    }

    public void listVendors(int choice, String value, boolean includeRetired) {
        List<Vendor> vendors = new ArrayList<>();

        try {
            if(includeRetired) {
                vendors = vendorRepository.findByUserId(SessionContext.getUser().getId());
            }
            else
            {
                vendors = vendorRepository.findByUserIdAndRetired(SessionContext.getUser().getId(), false);
            }

            if(choice == 2) {
                vendors = vendorRepository.findByUserIdAndRetired(SessionContext.getUser().getId(), includeRetired)
                        .stream().filter(v -> v.getTrade().equals(Trade.valueOf(value.toUpperCase()))).toList();
            }
            else if ((choice < 1) || (choice > 2)) {
                throw new IllegalArgumentException("Invalid choice: " + choice);
            }


            if(!vendors.isEmpty()) {
                System.out.println("| LIST OF VENDORS |");
                displayVendors(vendors);
            }
            else
            {
                System.out.println("There are no vendors listed.");
            }
        }
        catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
    }

    public void viewVendorDetail(Vendor vendor) {
        System.out.println("| VENDOR DETAILS |");
        displayVendors(List.of(vendor));
        System.out.println();

        List<Task> tasks = taskRepository.findByVendorId(vendor.getId());
        if(!tasks.isEmpty()) {
            System.out.println("| PROJECTS |");
            Table tasksTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]PROJECT[/]",
                            "[*blue, bold]PHASE[/]",
                            "[*blue, bold]TASK[/]",
                            "[*blue, bold]PROJECTED COST[/]"
                    );
            for(Task task : tasks) {
                Project project = null;
                Phase phase = phaseRepository.findById(task.getPhaseId()).orElse(null);
                if(phase != null) {
                    project = projectRepository.findById(phase.getProjectId()).orElse(null);
                }
                tasksTable.row((project != null ? project.getName() : "N/A"),   (phase != null ? phase.getName() : "N/A"), task.getName(), InputHandler.formatAsMoney(task.getProjectedCost().doubleValue()));
            }
            tasksTable.render();
        }
        else
        {
            System.out.println("This vendor is not assigned to any tasks.");
        }
    }

    public void displayVendors(List<Vendor> vendors) {
        Table vendorTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]TRADE[/]",
                        "[*blue, bold]PHONE[/]",
                        "[*blue, bold]EMAIL[/]",
                        "[*blue, bold]NOTES[/]",
                        "[*blue, bold]RETIRED?[/]"
                );
        vendors.forEach(vendor -> vendorTable.row(vendor.getName(), vendor.getTrade().name(), vendor.getPhone(), vendor.getEmail(), vendor.getNotes(), String.valueOf(vendor.isRetired())));
        vendorTable.render();
    }

    public void retireVendor(Vendor vendor) {
        vendor.setRetired(true);
        vendorRepository.save(vendor);
    }

    public void editVendor(Vendor vendor, String name, Trade trade, String phone, String email, String notes) {
        vendor.setName(name);
        vendor.setTrade(trade);
        vendor.setPhone(phone);
        vendor.setEmail(email);
        vendor.setNotes(notes);

        vendorRepository.save(vendor);
    }
}
