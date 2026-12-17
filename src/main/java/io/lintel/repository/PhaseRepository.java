package io.lintel.repository;

import io.lintel.model.Phase;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PhaseRepository extends MongoRepository<Phase, String> {
    List<Phase> findByProjectId(String projectId);
    List<Phase> findByProjectIdIn(Collection<String> projectIds);
}
