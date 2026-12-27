package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.alert.AlertManager;
import io.lintel.alert.AlertResult;
import io.lintel.enums.AlertType;
import io.lintel.model.Project;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final AlertManager alertManager;
    private final ProjectService projectService;

    public AlertService(AlertManager alertManager, ProjectService projectService) {
        this.alertManager = alertManager;
        this.projectService = projectService;
    }

    public void displayAlerts(AlertType alertType) {
        List<Project> projects = projectService.getAllActiveProjects();
        List<AlertResult> results = alertManager.evaluate(projects);
        if(alertType != null) {
            results = results.stream().filter(result -> result.alertType().equals(alertType)).toList();
        }
        displayAlertResults(results);
    }

    public void displayAlerts(List<Project> projects, AlertType alertType) {
        List<AlertResult> results = alertManager.evaluate(projects);
        if(alertType != null) {
            results = results.stream().filter(result -> result.alertType().equals(alertType)).toList();
        }
        displayAlertResults(results);
    }

    private void displayAlertResults(List<AlertResult> alertResults) {
        if(alertResults.isEmpty()) {
            System.out.println("No alerts found.\n");
        }
        else
        {
            System.out.println("| ALERTS |");
            Table table = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]PROJECT NAME[/]",
                            "[*blue, bold]ALERT TYPE[/]",
                            "[*blue, bold]SUBJECT[/]",
                            "[*blue, bold]MESSAGE[/]"
                    );
            for (AlertResult alertResult : alertResults) {
                table.row(alertResult.project().getName(), alertResult.alertType().getDisplayName(), alertResult.subject(), alertResult.message());
            }
            table.render();
        }
    }
}
