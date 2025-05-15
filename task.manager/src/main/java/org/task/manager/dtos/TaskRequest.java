package org.task.manager.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.task.manager.entity.User;
import org.task.manager.enums.Priority;
import org.task.manager.enums.TaskStatus;

import java.time.LocalDateTime;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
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

}
