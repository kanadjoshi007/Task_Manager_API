package org.task.manager.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.juli.logging.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.task.manager.dtos.TaskFilterRequest;
import org.task.manager.entity.Task;
import org.task.manager.entity.User;
import org.task.manager.enums.TaskStatus;
import org.task.manager.dtos.TaskRequest;
import org.task.manager.helper.TaskSpecifications;
import org.task.manager.repositories.TaskRepository;
import org.task.manager.repositories.UserRepository;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    //Create new task
    @Transactional
    public Task createTask(TaskRequest request, User creator) {

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(TaskStatus.TODO);
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setCreator(creator);
        task.setAssignee(request.getAssignee());

        return taskRepository.save(task);
    }

    public Page<Task> getAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable);
    }

    public Page<Task> getFilteredTask(TaskFilterRequest filterRequest, Pageable pageable ){

        Specification<Task> spec = TaskSpecifications.withFilters(filterRequest);
        return taskRepository.findAll(spec,pageable);
    }

    public Task updateStatus(Long id,TaskStatus newStatus){

        Task task = taskRepository.findById(id).orElseThrow(()->new RuntimeException("Task not found"));

        if(!newStatus.equals(task.getStatus()))
        {
            task.setStatus(newStatus);
            return taskRepository.save(task);
        }
        else
        {
            return task;
        }

    }

    // Update the task
    @Transactional
    public Task updateTask(TaskRequest request, Long id) {
        try {
            Task task = taskRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Task not found"));
            task.setTitle(request.getTitle());
            task.setDescription(request.getDescription());
            task.setAssignee(request.getAssignee());
            task.setDueDate(request.getDueDate());
            task.setStatus(request.getStatus());
            task.setPriority(request.getPriority());

            return taskRepository.save(task);

        } catch (RuntimeException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


//    @Transactional
//    public void assignTask(Long taskId, Long assigneeId ){
//
//        Task task = taskRepository.findById(taskId).orElseThrow(()->new EntityNotFoundException("Task not found with id: " + taskId));
//        User assignee = userRepository.findById(assigneeId).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + assigneeId));
//
//        if(task.getCreator().equals(assignee)){
//            throw new IllegalArgumentException("Cannot assign task to its creator");
//        }
//        task.setAssignee(assignee);
//        taskRepository.save(task);
//
//    }e

    // Delete the task
    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task not found");
        }
        taskRepository.deleteById(id);

    }
}
