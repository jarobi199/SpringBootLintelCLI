package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.Trade;
import io.lintel.model.Vendor;
import io.lintel.repository.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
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
        try {
            List<Vendor> vendors = switch (choice) {
                case 1 -> vendorRepository.findByUserIdAndRetired(SessionContext.getUser().getId(), includeRetired);
                case 2 -> vendorRepository.findByUserIdAndRetired(SessionContext.getUser().getId(), includeRetired)
                        .stream().filter(v -> v.getTrade().equals(Trade.valueOf(value.toUpperCase()))).toList();
                default ->  throw new IllegalArgumentException("Invalid choice: " + choice);
            };

            if(!vendors.isEmpty()) {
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
            else
            {
                System.out.println("There are no vendors listed.");
            }
        }
        catch (IllegalArgumentException e)
        {
            throw new RuntimeException(e);
        }
    }

}
