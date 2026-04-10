package com.taskmanager.service;

import com.taskmanager.dto.ColumnDto;
import com.taskmanager.dto.CreateColumnRequest;
import com.taskmanager.dto.ReorderColumnsRequest;
import com.taskmanager.dto.UpdateColumnRequest;
import com.taskmanager.exception.BadRequestException;
import com.taskmanager.model.BoardColumn;
import com.taskmanager.model.Project;
import com.taskmanager.repository.BoardColumnRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ColumnService {

    private final BoardColumnRepository boardColumnRepository;
    private final BoardQueryService boardQueryService;
    private final RealtimePublisher realtimePublisher;

    public ColumnService(
        BoardColumnRepository boardColumnRepository,
        BoardQueryService boardQueryService,
        RealtimePublisher realtimePublisher
    ) {
        this.boardColumnRepository = boardColumnRepository;
        this.boardQueryService = boardQueryService;
        this.realtimePublisher = realtimePublisher;
    }

    @Transactional
    public ColumnDto createColumn(Long projectId, CreateColumnRequest request) {
        Project project = boardQueryService.getProjectEntity(projectId);

        int nextPosition = boardColumnRepository.findByProjectIdOrderByPositionAsc(projectId).size();

        BoardColumn column = new BoardColumn();
        column.setProject(project);
        column.setTitle(request.title().trim());
        column.setPosition(nextPosition);

        BoardColumn saved = boardColumnRepository.save(column);
        realtimePublisher.publishBoardUpdated(projectId);

        return new ColumnDto(saved.getId(), saved.getTitle(), saved.getPosition(), List.of());
    }

    @Transactional
    public ColumnDto updateColumn(Long columnId, UpdateColumnRequest request) {
        BoardColumn column = boardQueryService.getColumnEntity(columnId);
        column.setTitle(request.title().trim());
        BoardColumn saved = boardColumnRepository.save(column);

        realtimePublisher.publishBoardUpdated(saved.getProject().getId());
        return new ColumnDto(saved.getId(), saved.getTitle(), saved.getPosition(), List.of());
    }

    @Transactional
    public void deleteColumn(Long columnId) {
        BoardColumn column = boardQueryService.getColumnEntity(columnId);
        Long projectId = column.getProject().getId();
        boardColumnRepository.delete(column);
        normalizeColumnPositions(projectId);
        realtimePublisher.publishBoardUpdated(projectId);
    }

    @Transactional
    public void reorderColumns(Long projectId, ReorderColumnsRequest request) {
        List<BoardColumn> columns = boardColumnRepository.findByProjectIdOrderByPositionAsc(projectId);
        if (columns.size() != request.columnIds().size()) {
            throw new BadRequestException("columnIds length mismatch");
        }

        Set<Long> existingIds = new HashSet<>();
        for (BoardColumn column : columns) {
            existingIds.add(column.getId());
        }

        Set<Long> requestedIds = new HashSet<>(request.columnIds());
        if (!existingIds.equals(requestedIds)) {
            throw new BadRequestException("columnIds must match existing project columns");
        }

        Map<Long, BoardColumn> byId = new HashMap<>();
        for (BoardColumn column : columns) {
            byId.put(column.getId(), column);
        }

        for (int i = 0; i < request.columnIds().size(); i++) {
            BoardColumn column = byId.get(request.columnIds().get(i));
            column.setPosition(i);
            boardColumnRepository.save(column);
        }

        realtimePublisher.publishBoardUpdated(projectId);
    }

    private void normalizeColumnPositions(Long projectId) {
        List<BoardColumn> columns = boardColumnRepository.findByProjectIdOrderByPositionAsc(projectId);
        for (int i = 0; i < columns.size(); i++) {
            BoardColumn column = columns.get(i);
            if (!Objects.equals(column.getPosition(), i)) {
                column.setPosition(i);
                boardColumnRepository.save(column);
            }
        }
    }
}
