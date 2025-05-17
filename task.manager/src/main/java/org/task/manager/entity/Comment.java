package org.task.manager.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;

    private String message;

    @ManyToOne
    private Task task;

    @ManyToOne
    private User author;


//    Creates a join table named comment_mentionedUserId (if not specified otherwise)
//    Adds two columns:
//      --> comment_id (foreign key to your Comment entity)
//      --> mentionedUserId (stores the Long values)
    @ElementCollection
    private Set<Long> mentionedUserId = new HashSet<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public Set<Long> getMentionedUserId() {
        return mentionedUserId;
    }

    public void setMentionedUserId(Set<Long> mentionedUserId) {
        this.mentionedUserId = mentionedUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
