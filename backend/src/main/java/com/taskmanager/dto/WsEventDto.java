package com.taskmanager.dto;

public record WsEventDto(
    String type,
    Long projectId,
    BoardDto board
) {
}
