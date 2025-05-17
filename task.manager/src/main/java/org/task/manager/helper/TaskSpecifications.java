package org.task.manager.helper;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.task.manager.dtos.TaskFilterRequest;
import org.task.manager.entity.Task;
import org.task.manager.enums.Priority;
import org.task.manager.enums.TaskStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskSpecifications {

    public static Specification<Task> withFilters(TaskFilterRequest request){

        return (root, query, criteriaBuilder)->{

            List<Predicate> predicates = new ArrayList<>();

            if(request.getTaskStatus()!= null)
            {
                predicates.add(criteriaBuilder.equal(root.get("status"),request.getTaskStatus()));
            }
            if(request.getPriority() != null)
            {
                predicates.add(criteriaBuilder.equal(root.get("priority"),request.getPriority()));
            }
            if(request.getDueDateFrom() != null)
            {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dueDate"),request.getDueDateFrom().atStartOfDay()));
            }
            if(request.getDueDateTo() != null)
            {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dueDate"),request.getDueDateTo().atTime(23,59,59)));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
