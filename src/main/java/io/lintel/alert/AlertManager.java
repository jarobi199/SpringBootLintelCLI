package io.lintel.alert;

import io.lintel.interfaces.AlertStrategy;
import io.lintel.model.Project;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AlertManager {
    private final List<AlertStrategy> strategies;

    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";

    public AlertManager(List<AlertStrategy> strategies) {
        this.strategies = strategies;
    }

    public List<AlertResult> evaluate(List<Project> projects) {
        return projects.stream()
                .flatMap(p -> strategies.stream()
                        .filter(s -> s.supports(p))
                        .flatMap(s -> s.evaluate(p).stream()))
                .sorted(Comparator.comparing(AlertResult::alertType)
                        .thenComparing(r -> r.project().getName()))
                .collect(Collectors.toList());
    }

}