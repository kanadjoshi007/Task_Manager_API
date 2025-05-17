package org.task.manager.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
public class TaskActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;


    @Enumerated(EnumType.STRING)
    private ActivityType type;

    @ManyToOne
    private Task task;

    @ManyToOne
    private User triggeredBy;

    private String description;

    @CreationTimestamp
    private LocalDateTime createdAt;

}
