package com.taskmanager.dto;

import java.util.List;

public record BoardDto(
    Long projectId,
    String projectName,
    String projectDescription,
    List<MemberDto> members,
    List<ColumnDto> columns
) {
}
