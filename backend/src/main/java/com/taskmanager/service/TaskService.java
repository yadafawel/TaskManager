package com.taskmanager.service;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.MoveTaskRequest;
import com.taskmanager.dto.TaskDto;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.model.BoardColumn;
import com.taskmanager.model.TaskCard;
import com.taskmanager.model.UserEntity;
import com.taskmanager.repository.TaskCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskCardRepository taskCardRepository;
    private final BoardQueryService boardQueryService;
    private final UserService userService;
    private final RealtimePublisher realtimePublisher;

    public TaskService(
        TaskCardRepository taskCardRepository,
        BoardQueryService boardQueryService,
        UserService userService,
        RealtimePublisher realtimePublisher
    ) {
        this.taskCardRepository = taskCardRepository;
        this.boardQueryService = boardQueryService;
        this.userService = userService;
        this.realtimePublisher = realtimePublisher;
    }

    @Transactional
    public TaskDto createTask(Long columnId, CreateTaskRequest request) {
        BoardColumn column = boardQueryService.getColumnEntity(columnId);
        int nextPosition = taskCardRepository.findByColumnIdOrderByPositionAsc(columnId).size();

        TaskCard task = new TaskCard();
        task.setColumn(column);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPosition(nextPosition);
        task.setDueDate(request.dueDate());

        if (request.assigneeId() != null) {
            UserEntity assignee = userService.getEntity(request.assigneeId());
            task.setAssignee(assignee);
        }

        TaskCard saved = taskCardRepository.save(task);
        realtimePublisher.publishBoardUpdated(column.getProject().getId());
        return toDto(saved);
    }

    @Transactional
    public TaskDto updateTask(Long taskId, UpdateTaskRequest request) {
        TaskCard task = boardQueryService.getTaskEntity(taskId);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());

        if (request.assigneeId() == null) {
            task.setAssignee(null);
        } else {
            task.setAssignee(userService.getEntity(request.assigneeId()));
        }

        TaskCard saved = taskCardRepository.save(task);
        realtimePublisher.publishBoardUpdated(saved.getColumn().getProject().getId());
        return toDto(saved);
    }

    @Transactional
    public void deleteTask(Long taskId) {
        TaskCard task = boardQueryService.getTaskEntity(taskId);
        Long projectId = task.getColumn().getProject().getId();
        Long columnId = task.getColumn().getId();

        taskCardRepository.delete(task);
        normalizeTaskPositions(columnId);

        realtimePublisher.publishBoardUpdated(projectId);
    }

    @Transactional
    public void moveTask(Long taskId, MoveTaskRequest request) {
        TaskCard task = boardQueryService.getTaskEntity(taskId);
        BoardColumn sourceColumn = task.getColumn();
        BoardColumn targetColumn = boardQueryService.getColumnEntity(request.targetColumnId());

        if (!sourceColumn.getProject().getId().equals(targetColumn.getProject().getId())) {
            throw new com.taskmanager.exception.BadRequestException("Cannot move task across projects");
        }

        if (sourceColumn.getId().equals(targetColumn.getId())) {
            moveInsideSameColumn(task, sourceColumn, request.targetPosition());
        } else {
            moveToAnotherColumn(task, sourceColumn, targetColumn, request.targetPosition());
        }

        realtimePublisher.publishBoardUpdated(sourceColumn.getProject().getId());
    }

    private void moveInsideSameColumn(TaskCard task, BoardColumn column, int targetPosition) {
        List<TaskCard> tasks = taskCardRepository.findByColumnIdOrderByPositionAsc(column.getId());
        tasks.removeIf(t -> t.getId().equals(task.getId()));

        int safeIndex = Math.max(0, Math.min(targetPosition, tasks.size()));
        tasks.add(safeIndex, task);

        for (int i = 0; i < tasks.size(); i++) {
            TaskCard current = tasks.get(i);
            current.setPosition(i);
            current.setColumn(column);
            taskCardRepository.save(current);
        }
    }

    private void moveToAnotherColumn(TaskCard task, BoardColumn sourceColumn, BoardColumn targetColumn, int targetPosition) {
        List<TaskCard> sourceTasks = taskCardRepository.findByColumnIdOrderByPositionAsc(sourceColumn.getId());
        sourceTasks.removeIf(t -> t.getId().equals(task.getId()));

        for (int i = 0; i < sourceTasks.size(); i++) {
            TaskCard current = sourceTasks.get(i);
            current.setPosition(i);
            taskCardRepository.save(current);
        }

        List<TaskCard> targetTasks = taskCardRepository.findByColumnIdOrderByPositionAsc(targetColumn.getId());
        int safeIndex = Math.max(0, Math.min(targetPosition, targetTasks.size()));

        task.setColumn(targetColumn);
        targetTasks.add(safeIndex, task);

        for (int i = 0; i < targetTasks.size(); i++) {
            TaskCard current = targetTasks.get(i);
            current.setColumn(targetColumn);
            current.setPosition(i);
            taskCardRepository.save(current);
        }
    }

    private void normalizeTaskPositions(Long columnId) {
        List<TaskCard> tasks = taskCardRepository.findByColumnIdOrderByPositionAsc(columnId);
        for (int i = 0; i < tasks.size(); i++) {
            TaskCard current = tasks.get(i);
            if (!current.getPosition().equals(i)) {
                current.setPosition(i);
                taskCardRepository.save(current);
            }
        }
    }

    private TaskDto toDto(TaskCard task) {
        return new TaskDto(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getPosition(),
            task.getColumn().getId(),
            task.getAssignee() != null ? task.getAssignee().getId() : null,
            task.getAssignee() != null ? task.getAssignee().getName() : null,
            task.getDueDate(),
            task.getUpdatedAt()
        );
    }
}
