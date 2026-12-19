package io.lintel.service;

import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.repository.PhaseRepository;
import io.lintel.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
public class BudgetService {
    private final PhaseRepository phaseRepository;
    private final TaskRepository taskRepository;

    public BudgetService(PhaseRepository phaseRepository, TaskRepository taskRepository) {
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
    }

    public List<Phase> phasesOf(Project project) {
        return phaseRepository.findByProjectId(project.getId());
    }

    public List<Task> tasksOf(Phase phase) {
        return taskRepository.findByPhaseId(phase.getId());
    }

    public List<Task> tasksOf(Project project) {
        List<String> phaseIds = phasesOf(project).stream().map(Phase::getId).toList();
        return taskRepository.findByPhaseIdIn(phaseIds);
    }

    public BigDecimal budget(Project project) {
        return phasesOf(project).stream().map(Phase::getBudget)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal estimated(List<Task> tasks) {
        return sum(tasks, Task::getEstimatedCost);
    }

    public BigDecimal actual(List<Task> tasks) {
        return sum(tasks, Task::getActualCost);
    }

    public BigDecimal projected(List<Task> tasks) {
        return sum(tasks, Task::getProjectedCost);
    }

    public LocalDate startDate(List<Task> tasks) {
        return tasks.stream().map(Task::getStartDate).min(Comparator.naturalOrder()).orElse(null);
    }

    public LocalDate endDate(List<Task> tasks) {
        return tasks.stream().map(Task::getEndDate).max(Comparator.naturalOrder()).orElse(null);
    }

    private BigDecimal sum(List<Task> tasks, Function<Task, BigDecimal> cost) {
        return tasks.stream().map(cost).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void displayPhasesTasks(List<Task> tasks) {
        tasks.forEach(task -> {
            Optional<Phase> optionalPhase = phaseRepository.findById(task.getPhaseId());
            System.out.println("Phase: " + (optionalPhase.isPresent() ? optionalPhase.get().getName() : " ")  + " > Task: " + task.getName());
        });
    }

    public void displayPhasesTasks(Project project) {
        List<Phase> phases = phasesOf(project);
        phases.forEach(phase -> {
            List<Task> tasks = tasksOf(phase);
            tasks.forEach(task -> {
                System.out.println("Phase: " + phase.getName() + " > Task: " + task.getName());
            });
        });
    }

}
