package com.taskmanager.controller;

import com.taskmanager.dto.CreateTaskRequest;
import com.taskmanager.dto.MoveTaskRequest;
import com.taskmanager.dto.TaskDto;
import com.taskmanager.dto.UpdateTaskRequest;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/columns/{columnId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto createTask(
        @PathVariable Long columnId,
        @Valid @RequestBody CreateTaskRequest request
    ) {
        return taskService.createTask(columnId, request);
    }

    @PutMapping("/tasks/{taskId}")
    public TaskDto updateTask(
        @PathVariable Long taskId,
        @Valid @RequestBody UpdateTaskRequest request
    ) {
        return taskService.updateTask(taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/move")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void moveTask(
        @PathVariable Long taskId,
        @Valid @RequestBody MoveTaskRequest request
    ) {
        taskService.moveTask(taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
    }
}
