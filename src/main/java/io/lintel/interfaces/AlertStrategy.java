package io.lintel.interfaces;

import io.lintel.alert.AlertResult;
import io.lintel.model.Project;

import java.util.List;

public interface AlertStrategy {
    boolean supports(Project project);
    List<AlertResult> evaluate(Project project);     // one project, several alerts
}