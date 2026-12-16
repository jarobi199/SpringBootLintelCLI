package io.lintel.alert;

import io.lintel.enums.AlertType;
import io.lintel.model.Project;

public record AlertResult (Project project, AlertType alertType, String subject, String message) {}