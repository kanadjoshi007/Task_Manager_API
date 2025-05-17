package org.task.manager.validators;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;

@Target({FIELD, PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TaskStatusValidator.class)
public @interface ValidTaskStatus {

    String message() default "Invalid status. Valid values: TODO, IN_PROGRESS, COMPLETED, ARCHIEVED";
    Class<?>[] group() default {};
    Class<? extends Payload>[] payload() default {};

}
