package org.task.manager.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import org.task.manager.entity.User;
import org.task.manager.enums.Priority;
import org.task.manager.enums.TaskStatus;

import java.time.LocalDateTime;

@Builder
public class TaskRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private LocalDateTime dueDate;

    @NotBlank
    private Priority priority;

    @NotBlank
    private TaskStatus status;

    @NotBlank
    private User assignee;

    public TaskRequest(String title, String description, LocalDateTime dueDate, Priority priority, TaskStatus status, User assignee) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.assignee = assignee;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }
}
