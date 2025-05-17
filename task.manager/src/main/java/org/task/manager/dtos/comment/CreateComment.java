package org.task.manager.dtos.comment;

import jakarta.validation.constraints.NotBlank;

public class CreateComment {
    @NotBlank
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
