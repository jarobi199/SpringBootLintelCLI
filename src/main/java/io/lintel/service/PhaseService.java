package io.lintel.service;

import io.lintel.exception.RuleViolationException;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.repository.PhaseRepository;
import io.lintel.repository.TaskRepository;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PhaseService {

    private final PhaseRepository phaseRepository;
    private final TaskRepository taskRepository;
    private final BudgetService budgetService;

    public PhaseService(PhaseRepository phaseRepository, TaskRepository taskRepository, BudgetService budgetService) {
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.budgetService = budgetService;
    }

    public boolean removePhase(Project project, Phase phase) {
        try {
            List<Task> phaseTasks = budgetService.tasksOf(phase);
            Set<String> ids = phaseTasks.stream().map(Task::getId).collect(Collectors.toSet());
            List<String> blockers = budgetService.tasksOf(project).stream()
                    .filter(task -> !ids.contains(task.getId()))
                    .filter(task -> task.getDependsOn().stream().anyMatch(ids::contains))
                    .map(Task::getName).toList();
            if (!blockers.isEmpty()) {
                throw new RuleViolationException(
                        "Tasks outside this phase depend on its tasks: " + blockers);
            }
            taskRepository.deleteAll(phaseTasks);
            phaseRepository.delete(phase);
            return true;
        } catch (RuleViolationException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void addPhase(Project project, String phaseName, BigDecimal budget, String notes) {
        Phase phase  = new Phase(project.getId(), phaseName, budget, notes);
        phaseRepository.save(phase);
    }

    public Phase listPhasesAndSelect(Project project) {
        List<Phase> phases = budgetService.phasesOf(project);
        return InputHandler.selectFromList(phases,  "Please select a phase:");
    }

    public void editPhase(Phase phase, String phaseName, BigDecimal budget, String notes) {
        phase.setName(phaseName);
        phase.setBudget(budget);
        phase.setNotes(notes);
        phaseRepository.save(phase);
    }
}
