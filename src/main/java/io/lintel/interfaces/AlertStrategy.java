package io.lintel.interfaces;

import io.lintel.model.Project;

public interface AlertStrategy {
    boolean supports(Project project);
    List<AlertResult> evaluate(Project project);     // one project, several alerts
}