package org.task.manager.dtos;

import jakarta.validation.constraints.NotNull;

public class TaskAssignmentRequest {

    @NotNull(message = "Assignee ID cannot be null")
    private Long assigneeId;

    public TaskAssignmentRequest(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }
}
