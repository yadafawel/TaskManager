package com.taskmanager.dto;

import com.taskmanager.model.ProjectRole;

import java.time.Instant;

public record MemberDto(
    Long userId,
    String name,
    String email,
    ProjectRole role,
    Instant joinedAt
) {
}
