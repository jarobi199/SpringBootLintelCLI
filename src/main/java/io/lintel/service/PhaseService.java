package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.exception.RuleViolationException;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.model.Vendor;
import io.lintel.repository.PhaseRepository;
import io.lintel.repository.TaskRepository;
import io.lintel.repository.VendorRepository;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PhaseService {

    private final PhaseRepository phaseRepository;
    private final TaskRepository taskRepository;
    private final VendorRepository vendorRepository;
    private final BudgetService budgetService;

    public PhaseService(PhaseRepository phaseRepository, TaskRepository taskRepository, VendorRepository vendorRepository, BudgetService budgetService) {
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.vendorRepository = vendorRepository;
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
        }
        catch (RuleViolationException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void addPhase(Project project, String phaseName, BigDecimal budget, String notes) {
        Phase phase  = new Phase(project.getId(), phaseName, budget, notes);
        phaseRepository.save(phase);
    }

    public Phase listPhasesAndSelect(Project project) {
        Phase phase = null;
        List<Phase> phases = budgetService.phasesOf(project);

        if(!phases.isEmpty()) {
            phase = InputHandler.selectFromList(phases,  "Please select a phase:");
        }
        else
        {
            System.out.println("There are no phases for this project.");
        }

        return phase;
    }

    public void editPhase(Phase phase, String phaseName, BigDecimal budget, String notes) {
        phase.setName(phaseName);
        phase.setBudget(budget);
        phase.setNotes(notes);
        phaseRepository.save(phase);
    }

    public void viewPhaseDetail(Project project, Phase phase) {
        System.out.println("| PHASE |");
        Table phaseTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]BUDGET[/]",
                        "[*blue, bold]NOTES[/]",
                        "[*blue, bold]ESTIMATED COST[/]",
                        "[*blue, bold]ACTUAL COST[/]",
                        "[*blue, bold]PROJECTED COST[/]",
                        "[*blue, bold]REMAINING BUDGET[/]",
                        "[*blue, bold]START DATE[/]",
                        "[*blue, bold]END DATE[/]"
                );
        List<Task> tasks = budgetService.tasksOf(phase);
        phaseTable.row(phase.getName(), InputHandler.formatAsMoney(phase.getBudget().doubleValue()),  phase.getNotes(), InputHandler.formatAsMoney(budgetService.estimated(tasks).doubleValue()),
                InputHandler.formatAsMoney(budgetService.actual(tasks).doubleValue()),  InputHandler.formatAsMoney(budgetService.projected(tasks).doubleValue()),
                InputHandler.formatAsMoney(phase.getBudget().subtract(budgetService.projected(tasks)).doubleValue()), InputHandler.displayDateAsString(budgetService.startDate(tasks)), InputHandler.displayDateAsString(budgetService.endDate(tasks)));
        phaseTable.render();
        System.out.println();

        if(!tasks.isEmpty()) {
            System.out.println("| TASKS |");
            Table taskTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]NAME[/]",
                            "[*blue, bold]START DATE[/]",
                            "[*blue, bold]END DATE[/]",
                            "[*blue, bold]STATUS[/]",
                            "[*blue, bold]VENDOR[/]",
                            "[*blue, bold]ESTIMATED COST[/]",
                            "[*blue, bold]ACTUAL COST[/]",
                            "[*blue, bold]PROJECTED COST[/]"
                    );
            tasks.forEach(task -> {
                String vendorName = "N/A";
                if(task.getVendorId() != null) {
                    Optional<Vendor> vendor = vendorRepository.findById(task.getVendorId());
                    if(vendor.isPresent()) {
                        vendorName = vendor.get().getName();
                    }
                }
                taskTable.row(task.getName(), task.getStartDate().toString(), task.getEndDate().toString(), task.getStatus().toString(),  vendorName,
                        InputHandler.formatAsMoney(task.getEstimatedCost().doubleValue()), InputHandler.formatAsMoney(task.getActualCost().doubleValue()), InputHandler.formatAsMoney(task.getProjectedCost().doubleValue()));
            });
            taskTable.render();
        }
    }

    public int countTasks(Phase phase) {
        return budgetService.tasksOf(phase).size();
    }

}
