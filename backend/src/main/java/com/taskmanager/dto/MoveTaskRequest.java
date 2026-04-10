package com.taskmanager.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MoveTaskRequest(
    @NotNull Long targetColumnId,
    @NotNull @Min(0) Integer targetPosition
) {
}
