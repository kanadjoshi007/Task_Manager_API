package org.task.manager.dtos;

import org.task.manager.enums.TaskStatus;
import org.task.manager.validators.ValidTaskStatus;

public class TaskStatusUpdateRequest {

    @ValidTaskStatus
    private TaskStatus status;

    public TaskStatusUpdateRequest(TaskStatus status) {
        this.status = status;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
