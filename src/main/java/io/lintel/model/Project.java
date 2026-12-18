package io.lintel.model;

import io.lintel.enums.ProjectStatus;
import io.lintel.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "projects")
public class Project  implements Summarizable {
    @Id
    private String id;
    private String userId;
    private String name;
    private String description;
    private ProjectStatus status = ProjectStatus.PLANNING;

    public Project() {
        //No argument constructor
    }

    public Project(String userId, String name, String description, ProjectStatus status) {
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return status == ProjectStatus.PLANNING || status == ProjectStatus.IN_PROGRESS;
    }

    @Override
    public String getLabel() {
        return name;
    }

}