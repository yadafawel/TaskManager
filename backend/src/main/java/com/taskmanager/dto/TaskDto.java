package com.taskmanager.dto;

import java.time.Instant;
import java.time.LocalDate;

public record TaskDto(
    Long id,
    String title,
    String description,
    Integer position,
    Long columnId,
    Long assigneeId,
    String assigneeName,
    LocalDate dueDate,
    Instant updatedAt
) {
}
