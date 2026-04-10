package com.taskmanager.service;

import com.taskmanager.dto.WsEventDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealtimePublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final BoardQueryService boardQueryService;

    public RealtimePublisher(SimpMessagingTemplate messagingTemplate, BoardQueryService boardQueryService) {
        this.messagingTemplate = messagingTemplate;
        this.boardQueryService = boardQueryService;
    }

    public void publishBoardUpdated(Long projectId) {
        WsEventDto event = new WsEventDto("BOARD_UPDATED", projectId, boardQueryService.getBoard(projectId));
        messagingTemplate.convertAndSend("/topic/projects/" + projectId, event);
    }
}
