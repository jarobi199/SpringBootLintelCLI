package io.lintel.model;

import io.lintel.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "phases")
public class Phase implements Summarizable {
    @Id
    private String id;
    private String projectId;
    private String name;
    private BigDecimal budget;
    private String notes;

    public Phase() {
        //No argument constructor
    }

    public Phase(String projectId, String name, BigDecimal budget, String notes) {
        this.projectId = projectId;
        this.name = name;
        this.budget = budget;
        this.notes = notes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String getLabel() {
        return name;
    }
}