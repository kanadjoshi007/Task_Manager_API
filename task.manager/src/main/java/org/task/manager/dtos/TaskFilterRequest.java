package org.task.manager.dtos;

import org.task.manager.enums.Priority;
import org.task.manager.enums.TaskStatus;

import java.time.LocalDate;

public class TaskFilterRequest {

    private TaskStatus taskStatus;
    private Priority priority;
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;

    public TaskStatus getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(TaskStatus taskStatus) {
        this.taskStatus = taskStatus;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDateFrom() {
        return dueDateFrom;
    }

    public void setDueDateFrom(LocalDate dueDateFrom) {
        this.dueDateFrom = dueDateFrom;
    }

    public LocalDate getDueDateTo() {
        return dueDateTo;
    }

    public void setDueDateTo(LocalDate dueDateTo) {
        this.dueDateTo = dueDateTo;
    }
}
