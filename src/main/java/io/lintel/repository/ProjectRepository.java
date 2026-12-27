package io.lintel.repository;

import io.lintel.enums.ProjectStatus;
import io.lintel.model.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByUserId(String userId);
    List<Project> findByUserIdAndStatusIn(String userId, Collection<ProjectStatus> statuses);
}