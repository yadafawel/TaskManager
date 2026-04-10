package com.taskmanager.dto;

import java.util.List;

public record ColumnDto(
    Long id,
    String title,
    Integer position,
    List<TaskDto> tasks
) {
}
