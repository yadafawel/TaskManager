package com.taskmanager.controller;

import com.taskmanager.dto.ColumnDto;
import com.taskmanager.dto.CreateColumnRequest;
import com.taskmanager.dto.ReorderColumnsRequest;
import com.taskmanager.dto.UpdateColumnRequest;
import com.taskmanager.service.ColumnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ColumnController {

    private final ColumnService columnService;

    public ColumnController(ColumnService columnService) {
        this.columnService = columnService;
    }

    @PostMapping("/projects/{projectId}/columns")
    @ResponseStatus(HttpStatus.CREATED)
    public ColumnDto createColumn(
        @PathVariable Long projectId,
        @Valid @RequestBody CreateColumnRequest request
    ) {
        return columnService.createColumn(projectId, request);
    }

    @PutMapping("/columns/{columnId}")
    public ColumnDto updateColumn(
        @PathVariable Long columnId,
        @Valid @RequestBody UpdateColumnRequest request
    ) {
        return columnService.updateColumn(columnId, request);
    }

    @PatchMapping("/projects/{projectId}/columns/reorder")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reorderColumns(
        @PathVariable Long projectId,
        @Valid @RequestBody ReorderColumnsRequest request
    ) {
        columnService.reorderColumns(projectId, request);
    }

    @DeleteMapping("/columns/{columnId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteColumn(@PathVariable Long columnId) {
        columnService.deleteColumn(columnId);
    }
}
