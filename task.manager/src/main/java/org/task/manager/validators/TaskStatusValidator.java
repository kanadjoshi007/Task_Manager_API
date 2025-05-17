package org.task.manager.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.task.manager.enums.TaskStatus;

public class TaskStatusValidator implements ConstraintValidator<ValidTaskStatus, String> {

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {

        if(s == null) return true;

        try{
            TaskStatus.valueOf(s.toUpperCase());
            return true;
        }catch (Exception e)
        {
            return false;
        }
    }
}
