package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.authentication.SessionContext;
import io.lintel.model.*;
import io.lintel.repository.PhaseRepository;
import io.lintel.repository.ProjectRepository;
import io.lintel.repository.TaskRepository;
import io.lintel.repository.VendorRepository;
import io.lintel.util.BarChartUtil;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ReportsService {

    private final ProjectRepository projectRepository;
    private final VendorRepository vendorRepository;
    private final TaskRepository taskRepository;
    private final PhaseRepository phaseRepository;
    private final BudgetService budgetService;

    public ReportsService(ProjectRepository projectRepository, VendorRepository vendorRepository, TaskRepository taskRepository, PhaseRepository phaseRepository, BudgetService budgetService) {
        this.projectRepository = projectRepository;
        this.vendorRepository = vendorRepository;
        this.taskRepository = taskRepository;
        this.phaseRepository = phaseRepository;
        this.budgetService = budgetService;
    }

    public void spendByVendor() {
        List<Vendor> vendors = vendorRepository.findByUserId(SessionContext.getUser().getId());
        List<VendorSpendLine> vendorSpendLines = new ArrayList<>();

        for(Vendor vendor : vendors) {
            List<Task> tasks = taskRepository.findByVendorId(vendor.getId());
            BigDecimal projectTotal = tasks.stream().map(Task::getProjectedCost).reduce(BigDecimal.ZERO, BigDecimal::add);
            int taskCount =tasks.size();
            vendorSpendLines.add(new VendorSpendLine(vendor.getName(), taskCount, projectTotal));
        }
        vendorSpendLines = vendorSpendLines.stream().sorted(Comparator.comparing(VendorSpendLine::projectTotal).reversed()).toList();

        if(!vendorSpendLines.isEmpty()) {
            BarChartUtil.Builder barChartBuilder = BarChartUtil.builder()
                    .title("SPEND BY VENDOR")
                    .valueFormat("%.1f");
            for(VendorSpendLine vsl : vendorSpendLines) {
                if(vsl.taskCount() > 0) {
                    barChartBuilder.bar(vsl.vendorName(), vsl.projectTotal().doubleValue(), vsl.taskCount() + " tastings");
                }
            }
            barChartBuilder.render();
        }
        else
        {
            System.out.println("There are either no vendors listed or vendors assigned to tasks.");
        }
    }

    public void mostExpensiveTasks() {
       List<Project>  projects = projectRepository.findByUserId(SessionContext.getUser().getId());
       for(Project project : projects) {
           List<Task>  tasks = budgetService.tasksOf(project).stream().sorted(Comparator.comparing(Task::getProjectedCost).reversed()).toList();
           System.out.println("| MOST EXPENSIVE TASKS |");
           Table mostExpensiveTable = Clique.table(TableType.BOX_DRAW)
                   .headers(
                           "[*blue, bold]PROJECT[/]",
                           "[*blue, bold]PHASE[/]",
                           "[*blue, bold]TASK[/]",
                           "[*blue, bold]COST MODEL TYPE[/]",
                           "[*blue, bold]PROJECTED COST[/]"
                   );
           tasks.forEach(task -> {
           Phase phase = phaseRepository.findById(task.getPhaseId()).orElse(null);
               mostExpensiveTable.row(project.getName(), phase != null ? phase.getName() : null, task.getName(), task.getCostModel().getClass().getSimpleName(), InputHandler.formatAsMoney(task.getProjectedCost().doubleValue()));
           });
           mostExpensiveTable.render();
       }
    }

    public void budgetTree(Project project) {
        List<BudgetLine>  budgetLines = new ArrayList<>();

        //Project
        BigDecimal projectBudget = budgetService.budget(project);
        BigDecimal projectedCosts =  budgetService.projected(budgetService.tasksOf(project));
        budgetLines.add(new BudgetLine(project.getClass().getSimpleName(), project.getName(), null, null, null, projectBudget, (projectedCosts.compareTo(projectBudget) > 0)));

        //Phase
        List<Phase> phases = budgetService.phasesOf(project);
        for(Phase phase : phases) {
            BigDecimal phaseProjectedCosts =  budgetService.projected(budgetService.tasksOf(phase));
            budgetLines.add(new BudgetLine(phase.getClass().getSimpleName(), phase.getName(), null, null, null, phase.getBudget(), (phaseProjectedCosts.compareTo(phase.getBudget()) > 0)));
        }

        //Task
        List<Task> tasks = budgetService.tasksOf(project);
        for(Task task : tasks) {
            budgetLines.add(new BudgetLine(task.getClass().getSimpleName(), task.getName(), task.getEstimatedCost(), task.getActualCost(), task.getProjectedCost(), null, false));
        }

        System.out.println("| BUDGET TREE |");
        Table budgetLinesTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]DEPTH[/]",
                        "[*blue, bold]LABEL[/]",
                        "[*blue, bold]ESTIMATED COST[/]",
                        "[*blue, bold]ACTUAL COST[/]",
                        "[*blue, bold]PROJECTED COST[/]",
                        "[*blue, bold]BUDGET[/]",
                        "[*blue, bold]OVER BUDGET?[/]"
                );
        budgetLines.forEach(budgetLine -> budgetLinesTable.row(budgetLine.depth(), budgetLine.label(), (budgetLine.estimatedCost() != null) ? InputHandler.formatAsMoney(budgetLine.estimatedCost().doubleValue()) : "N/A",
                (budgetLine.actualCost() != null) ? InputHandler.formatAsMoney(budgetLine.actualCost().doubleValue()) : "N/A",
                (budgetLine.projectedCost() != null) ? InputHandler.formatAsMoney(budgetLine.projectedCost().doubleValue()) : "N/A",
                (budgetLine.budget() != null) ? InputHandler.formatAsMoney(budgetLine.budget().doubleValue()) : "N/A",
                (budgetLine.overBudget()) ? "[red, bold]YES[/]" : ""));
        budgetLinesTable.render();
    }

    public void projectSchedule(Project project) {
        System.out.println("| PROJECT SCHEDULE |");
        System.out.println("PROJECT: " + project.getName());
        System.out.println();

        System.out.println("| PHASES |");
        System.out.println();
        List<Phase> phases = budgetService.phasesOf(project);
        if(phases.isEmpty()) {
            System.out.println("There are no phases for this project.");
        }
        else
        {
            for(Phase phase : phases) {
                List<Task> tasks = budgetService.tasksOf(phase).stream().sorted(Comparator.comparing(Task::getStartDate)).toList();
                LocalDate startDate = budgetService.startDate(tasks);
                LocalDate endDate =  budgetService.endDate(tasks);

                System.out.println("PHASE NAME: " + phase.getName());
                System.out.println("START DATE: " + startDate);
                System.out.println("END DATE: " + endDate);
                System.out.println("LENGTH IN DAYS: " + ((startDate != null && endDate != null) ? ChronoUnit.DAYS.between(startDate, endDate) : 0));
                System.out.println();

                if(tasks.isEmpty()) {
                    System.out.println("There are no tasks for this phase.");
                }
                else
                {
                    Table taskTable = Clique.table(TableType.BOX_DRAW)
                            .headers(
                                    "[*blue, bold]TASK[/]",
                                    "[*blue, bold]START DATE[/]",
                                    "[*blue, bold]END DATE[/]",
                                    "[*blue, bold]STATUS[/]"
                            );
                    tasks.forEach(t -> taskTable.row(t.getName(), t.getStartDate().toString(), t.getEndDate().toString(), t.getStatus().name()));
                    taskTable.render();
                }
                System.out.println("------------------------------------------------------------------------");
                System.out.println();
            }
        }
    }
}
