package io.lintel.service;

import io.lintel.authentication.SessionContext;
import io.lintel.enums.ProjectStatus;
import io.lintel.model.Project;
import io.lintel.repository.ProjectRepository;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public void createProject(String projectName, String projectDescription) {
        Project project = new Project(SessionContext.getUser().getId(), projectName, projectDescription, ProjectStatus.PLANNING);
        projectRepository.save(project);

    }
}
