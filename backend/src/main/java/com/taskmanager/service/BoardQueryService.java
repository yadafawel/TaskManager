package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.exception.NotFoundException;
import com.taskmanager.model.BoardColumn;
import com.taskmanager.model.Project;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.model.TaskCard;
import com.taskmanager.repository.BoardColumnRepository;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class BoardQueryService {

    private final ProjectRepository projectRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final TaskCardRepository taskCardRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public BoardQueryService(
        ProjectRepository projectRepository,
        BoardColumnRepository boardColumnRepository,
        TaskCardRepository taskCardRepository,
        ProjectMemberRepository projectMemberRepository
    ) {
        this.projectRepository = projectRepository;
        this.boardColumnRepository = boardColumnRepository;
        this.taskCardRepository = taskCardRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Transactional(readOnly = true)
    public BoardDto getBoard(Long projectId) {
        Project project = getProjectEntity(projectId);
        List<MemberDto> members = projectMemberRepository.findByProjectId(projectId).stream()
            .map(member -> new MemberDto(
                member.getUser().getId(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getJoinedAt()
            ))
            .toList();

        List<ColumnDto> columns = boardColumnRepository.findByProjectIdOrderByPositionAsc(projectId).stream()
            .map(this::toColumnDto)
            .toList();

        return new BoardDto(
            project.getId(),
            project.getName(),
            project.getDescription(),
            members,
            columns
        );
    }

    @Transactional(readOnly = true)
    public Project getProjectEntity(Long projectId) {
        return projectRepository.findById(projectId)
            .orElseThrow(() -> new NotFoundException("Project not found: " + projectId));
    }

    @Transactional(readOnly = true)
    public BoardColumn getColumnEntity(Long columnId) {
        return boardColumnRepository.findById(columnId)
            .orElseThrow(() -> new NotFoundException("Column not found: " + columnId));
    }

    @Transactional(readOnly = true)
    public TaskCard getTaskEntity(Long taskId) {
        return taskCardRepository.findById(taskId)
            .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));
    }

    @Transactional(readOnly = true)
    public ProjectMember getMemberEntity(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
            .orElseThrow(() -> new NotFoundException("Member not found for project/user: " + projectId + "/" + userId));
    }

    private ColumnDto toColumnDto(BoardColumn column) {
        List<TaskDto> tasks = taskCardRepository.findByColumnIdOrderByPositionAsc(column.getId()).stream()
            .sorted(Comparator.comparingInt(TaskCard::getPosition))
            .map(task -> new TaskDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPosition(),
                column.getId(),
                task.getAssignee() != null ? task.getAssignee().getId() : null,
                task.getAssignee() != null ? task.getAssignee().getName() : null,
                task.getDueDate(),
                task.getUpdatedAt()
            ))
            .toList();

        return new ColumnDto(
            column.getId(),
            column.getTitle(),
            column.getPosition(),
            tasks
        );
    }
}
