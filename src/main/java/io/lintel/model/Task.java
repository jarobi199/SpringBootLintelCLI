package io.lintel.model;

import io.lintel.enums.TaskStatus;
import io.lintel.exception.RuleViolationException;
import io.lintel.interfaces.CostModel;
import io.lintel.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "tasks")
public class Task implements Summarizable {
    @Id
    private String id;
    private String phaseId;
    private String vendorId;
    private String name;
    private LocalDate startDate;
    private int durationDays;
    private TaskStatus status = TaskStatus.NOT_STARTED;
    private BigDecimal actualCost;                      // null unless DONE and recorded
    private CostModel costModel;                        // embedded strategy + its inputs
    private List<String> dependsOn = new ArrayList<>();
    private String notes;

    public Task() {
        //No argument constructor
    }

    public Task(String phaseId, String vendorId, String name, LocalDate startDate, int durationDays, TaskStatus status, CostModel costModel, String notes) {
        this.phaseId = phaseId;
        this.vendorId = vendorId;
        this.name = name;
        this.startDate = startDate;
        this.durationDays = durationDays;
        this.status = status;
        this.costModel = costModel;
        this.notes = notes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhaseId() {
        return phaseId;
    }

    public void setPhaseId(String phaseId) {
        this.phaseId = phaseId;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }

    public CostModel getCostModel() {
        return costModel;
    }

    public void setCostModel(CostModel costModel) {
        this.costModel = costModel;
    }

    public List<String> getDependsOn() {
        return dependsOn;
    }

    public void setDependsOn(List<String> dependsOn) {
        this.dependsOn = dependsOn;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDate getEndDate() {
        return startDate.plusDays(durationDays - 1L);
    }

    public BigDecimal getEstimatedCost() {
        return costModel.calculateEstimate();
    }

    public BigDecimal getActualCost() {
        return actualCost == null ? BigDecimal.ZERO : actualCost;
    }

    public BigDecimal getProjectedCost() {
        return actualCost != null ? actualCost : getEstimatedCost();
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        if (status != TaskStatus.DONE) {
            actualCost = null;    // actual means final cost
        }
    }

    public void recordActualCost(BigDecimal amount) {
        if (status != TaskStatus.DONE) {
            throw new RuleViolationException("Mark the task DONE before recording its actual cost.");
        }
        actualCost = amount;
    }

    @Override
    public String getLabel() {
        return name + " (" + startDate + ")";
    }
}
