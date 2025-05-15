package org.task.manager.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.juli.logging.Log;
import org.springframework.stereotype.Service;
import org.task.manager.entity.Task;
import org.task.manager.entity.User;
import org.task.manager.enums.TaskStatus;
import org.task.manager.dtos.TaskRequest;
import org.task.manager.repositories.TaskRepository;
import org.task.manager.repositories.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final Log log;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    //Create new task
    @Transactional
    public Task createTask(TaskRequest request, User creator) {

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.TODO)
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .creator(creator)
                .assignee(request.getAssignee())
                .build();

        //        Task task = new Task();
        //
        //        task.setTitle(request.getTitle());
        //        task.setDescription(request.getDescription());
        //        task.setStatus(TaskStatus.TODO);
        //        task.setPriority(request.getPriority());
        //        task.setDueDate(request.getDueDate());
        //        task.setUser(creator);

        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {

        return taskRepository.findAll();
    }

    public Task updateStatus(Long id,TaskStatus newStatus){

        Task task = taskRepository.findById(id).orElseThrow(()->new RuntimeException("Task not found"));


        if(!newStatus.equals(task.getStatus()))
        {
            log.info("Updating task " + id +" status from "+ task.getStatus()+ " to "+newStatus);
            task.setStatus(newStatus);
            return taskRepository.save(task);
        }
        else
        {
            log.debug("Task "+id +" status already set to " +newStatus);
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
//    }

    // Delete the task
    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task not found");
        }
        taskRepository.deleteById(id);

    }
}
