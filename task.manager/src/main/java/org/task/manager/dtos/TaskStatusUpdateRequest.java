package org.task.manager.dtos;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.Constraint;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.task.manager.enums.TaskStatus;


@Data
public class TaskStatusUpdateRequest {

    @NotBlank
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
}
