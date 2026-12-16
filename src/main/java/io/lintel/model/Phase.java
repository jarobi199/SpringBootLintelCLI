package io.lintel.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Phase extends BudgetComposite {
    private String name;
    private BigDecimal budget;
    private List<Task> tasks = new ArrayList<>();

    public Phase() {
        //No argument constructor
    }

    public Phase(String name, BigDecimal budget) {
        this.name = name;
        this.budget = budget;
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

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public String getLabel() {
        return "";
    }

    @Override
    public List<Task> getChildren() {
        return tasks;
    }

}
