package org.task.manager.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class TaskAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Task task;

    @ManyToOne
    private User previousAssignee;

    @ManyToOne
    private User newAssignee;

    private LocalDateTime assignedAt;

    public TaskAssignment(Task task, User previousAssignee, User newAssignee, LocalDateTime assignedAt) {
        this.task = task;
        this.previousAssignee = previousAssignee;
        this.newAssignee = newAssignee;
        this.assignedAt = assignedAt;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public User getPreviousAssignee() {
        return previousAssignee;
    }

    public void setPreviousAssignee(User previousAssignee) {
        this.previousAssignee = previousAssignee;
    }

    public User getNewAssignee() {
        return newAssignee;
    }

    public void setNewAssignee(User newAssignee) {
        this.newAssignee = newAssignee;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
}
