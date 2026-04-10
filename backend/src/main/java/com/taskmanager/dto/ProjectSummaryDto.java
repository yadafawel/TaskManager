package com.taskmanager.dto;

import java.time.Instant;

public record ProjectSummaryDto(
    Long id,
    String name,
    String description,
    Long ownerId,
    String ownerName,
    Instant createdAt
) {
}
