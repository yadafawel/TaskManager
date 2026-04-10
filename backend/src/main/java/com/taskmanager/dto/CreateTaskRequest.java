package com.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateTaskRequest(
    @NotBlank @Size(max = 180) String title,
    @Size(max = 2500) String description,
    Long assigneeId,
    LocalDate dueDate
) {
}
