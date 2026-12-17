package io.lintel.repository;

import io.lintel.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByPhaseId(String phaseId);
    List<Task> findByVendorId(String vendorId);
    List<Task> findByPhaseIdIn(Collection<String> phaseIds);
}
