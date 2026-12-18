package io.lintel.repository;

import io.lintel.model.Vendor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorRepository extends MongoRepository<Vendor, String> {
    List<Vendor> findByUserId(String userId);
    List<Vendor> findByUserIdAndRetiredFalse(String userId);
}
