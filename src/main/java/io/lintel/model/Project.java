package io.lintel.model;

import io.lintel.enums.ProjectStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "projects")
public class Project extends BudgetComposite {
    @Id
    private String id;
    private String userId;
    private String name;
    private String description;
    private ProjectStatus status;
    private List<Phase> phases = new ArrayList<>();

    // calculated, never stored
    public BigDecimal getBudget() {
        return phases.stream().map(Phase::getBudget)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isActive() {
        return status == ProjectStatus.PLANNING || status == ProjectStatus.IN_PROGRESS;
    }

    @Override
    public String getLabel() {
        return "";
    }

    @Override
    public List<Phase> getChildren() {
        return phases;
    }

}

//	id, userId, name, description, status (enum ProjectStatus), List<Phase> phases.
//	Extends BudgetComposite. Calculated, never stored: getBudget() (sum of phase budgets),
//	the three costs, and the start and end dates. Helpers: findTask(id), getAllTasks(), getDependents(id),
//	wouldCreateCycle(taskId, dependsOnId), isActive() (status PLANNING or IN_PROGRESS).
//	Own MongoDB collection; the whole tree is embedded.