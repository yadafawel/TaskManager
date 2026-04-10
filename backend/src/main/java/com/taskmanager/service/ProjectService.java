package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.exception.BadRequestException;
import com.taskmanager.model.*;
import com.taskmanager.repository.BoardColumnRepository;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final UserService userService;
    private final BoardQueryService boardQueryService;
    private final RealtimePublisher realtimePublisher;

    public ProjectService(
        ProjectRepository projectRepository,
        ProjectMemberRepository projectMemberRepository,
        BoardColumnRepository boardColumnRepository,
        UserService userService,
        BoardQueryService boardQueryService,
        RealtimePublisher realtimePublisher
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.boardColumnRepository = boardColumnRepository;
        this.userService = userService;
        this.boardQueryService = boardQueryService;
        this.realtimePublisher = realtimePublisher;
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDto> listProjects() {
        return projectRepository.findAll().stream()
            .map(project -> new ProjectSummaryDto(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getId(),
                project.getOwner().getName(),
                project.getCreatedAt()
            ))
            .toList();
    }

    @Transactional
    public ProjectSummaryDto createProject(CreateProjectRequest request) {
        UserEntity owner = userService.getEntity(request.ownerId());

        Project project = new Project();
        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setProject(savedProject);
        ownerMembership.setUser(owner);
        ownerMembership.setRole(ProjectRole.OWNER);
        projectMemberRepository.save(ownerMembership);

        createDefaultColumns(savedProject);

        return new ProjectSummaryDto(
            savedProject.getId(),
            savedProject.getName(),
            savedProject.getDescription(),
            owner.getId(),
            owner.getName(),
            savedProject.getCreatedAt()
        );
    }

    @Transactional
    public ProjectSummaryDto updateProject(Long projectId, UpdateProjectRequest request) {
        Project project = boardQueryService.getProjectEntity(projectId);
        project.setName(request.name().trim());
        project.setDescription(request.description());

        Project saved = projectRepository.save(project);
        realtimePublisher.publishBoardUpdated(projectId);

        return new ProjectSummaryDto(
            saved.getId(),
            saved.getName(),
            saved.getDescription(),
            saved.getOwner().getId(),
            saved.getOwner().getName(),
            saved.getCreatedAt()
        );
    }

    @Transactional
    public void deleteProject(Long projectId) {
        Project project = boardQueryService.getProjectEntity(projectId);
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public BoardDto getBoard(Long projectId) {
        return boardQueryService.getBoard(projectId);
    }

    @Transactional
    public MemberDto addMember(Long projectId, AddMemberRequest request) {
        Project project = boardQueryService.getProjectEntity(projectId);
        UserEntity user = userService.getEntity(request.userId());

        projectMemberRepository.findByProjectIdAndUserId(projectId, request.userId()).ifPresent(existing -> {
            throw new BadRequestException("User is already member of this project");
        });

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(parseRole(request.role()));

        ProjectMember saved = projectMemberRepository.save(member);
        realtimePublisher.publishBoardUpdated(projectId);

        return new MemberDto(
            saved.getUser().getId(),
            saved.getUser().getName(),
            saved.getUser().getEmail(),
            saved.getRole(),
            saved.getJoinedAt()
        );
    }

    @Transactional
    public void removeMember(Long projectId, Long userId) {
        ProjectMember member = boardQueryService.getMemberEntity(projectId, userId);
        if (member.getRole() == ProjectRole.OWNER) {
            throw new BadRequestException("Project owner cannot be removed");
        }

        projectMemberRepository.delete(member);
        realtimePublisher.publishBoardUpdated(projectId);
    }

    private ProjectRole parseRole(String value) {
        if (value == null || value.isBlank()) {
            return ProjectRole.MEMBER;
        }
        try {
            return ProjectRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid role: " + value);
        }
    }

    private void createDefaultColumns(Project project) {
        String[] titles = {"Backlog", "In Progress", "Done"};
        for (int i = 0; i < titles.length; i++) {
            BoardColumn column = new BoardColumn();
            column.setTitle(titles[i]);
            column.setProject(project);
            column.setPosition(i);
            boardColumnRepository.save(column);
        }
    }
}
