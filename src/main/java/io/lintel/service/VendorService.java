package io.lintel.service;

import io.lintel.authentication.SessionContext;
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
        List<Vendor> vendors = vendorRepository.findByUserIdAndRetiredFalse(SessionContext.getUser().getId());

        if(!vendors.isEmpty()) {
            vendor = InputHandler.selectFromList(vendors,  "Please select a vendor:");
        }
        else
        {
            System.out.println("There are no vendors listed.");
        }

        return vendor;
    }

}
