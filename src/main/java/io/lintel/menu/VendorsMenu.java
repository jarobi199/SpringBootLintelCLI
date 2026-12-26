package io.lintel.menu;

import io.lintel.enums.Trade;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Vendor;
import io.lintel.service.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class VendorsMenu implements IMenu {

    private final VendorService vendorService;

    public VendorsMenu(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> listVendors();
                case 2 -> addVendor();
                case 3 -> viewVendorDetail();
                case 4 -> editVendor();
                case 5 -> retireVendor();
            }
        }
        while (choice != 0);
    }

    public void editVendor() {
        Vendor vendor = vendorService.listAllVendorsAndSelect();
        if (vendor != null) {
            System.out.println("Enter the vendor's new name:");
            String name = InputHandler.getStringInput();
            System.out.println("Enter the vendor's new trade ( ELECTRICAL, PLUMBING, CARPENTRY, FLOORING, PAINTING, HVAC, ROOFING,\n" +
                    "    MASONRY, GENERAL_CONTRACTOR, OTHER):");
            Trade trade = Trade.valueOf(InputHandler.getStringInput().toUpperCase());
            System.out.println("Enter the vendor's new phone number:");
            String phone = InputHandler.getStringInput();
            System.out.println("Enter the vendor's new email address:");
            String email = InputHandler.getStringInput();
            System.out.println("Enter any new optional notes");
            String notes = InputHandler.getStringInput();

            vendorService.editVendor(vendor, name, trade, phone, email, notes);
            System.out.println("The vendor has been edited successfully!");
        }
    }

    public void retireVendor() {
        Vendor vendor = vendorService.listNonRetiredVendorsAndSelect();
        if (vendor != null) {
            System.out.println("Are you sure you want to retire this vendor? (Y/N):");
            boolean answer = InputHandler.getBooleanInput();
            if (answer) {
                vendorService.retireVendor(vendor);
                System.out.println("The vendor has been successfully retired!");
            }
        }
    }

    public void viewVendorDetail() {
        Vendor vendor = vendorService.listAllVendorsAndSelect();
        if (vendor != null) {
            vendorService.viewVendorDetail(vendor);
        }
    }

    public void listVendors() {
        String value = null;

        System.out.println("Please select a filter:");
        System.out.println("[1] No filter");
        System.out.println("[2] Filter by trade");
        int choice = InputHandler.getIntegerInput();
        if (choice == 2) {
            System.out.println("Enter the trade value to filter by ( ELECTRICAL, PLUMBING, CARPENTRY, FLOORING, PAINTING, HVAC, ROOFING,\n" +
                    "    MASONRY, GENERAL_CONTRACTOR, OTHER:");
            value = InputHandler.getStringInput();
        }
        System.out.println("Would you like to include retired vendors in the list? (Y/N)");
        boolean includeRetired = InputHandler.getBooleanInput();

        vendorService.listVendors(choice, value, includeRetired);
    }

    public void addVendor() {
        System.out.println("Enter the vendor name:");
        String name = InputHandler.getStringInput();
        System.out.println("Enter the vendor's trade ( ELECTRICAL, PLUMBING, CARPENTRY, FLOORING, PAINTING, HVAC, ROOFING,\n" +
                "    MASONRY, GENERAL_CONTRACTOR, OTHER:");
        Trade trade = Trade.valueOf(InputHandler.getStringInput().toUpperCase());
        System.out.println("Enter the vendor's phone number:");
        String phone = InputHandler.getStringInput();
        System.out.println("Enter the vendor's email address:");
        String email = InputHandler.getStringInput();
        System.out.println("Enter any optional notes");
        String notes = InputHandler.getStringInput();

        vendorService.addVendor(name, trade, phone, email, notes);
        System.out.println("The vendor has been successfully added!");
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] List vendors");
        System.out.println("[2] Add vendor");
        System.out.println("[3] View vendor detail");
        System.out.println("[4] Edit vendor");
        System.out.println("[5] Retire vendor");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}