package org.task.manager.controllers;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.task.manager.dtos.TaskStatusUpdateRequest;
import org.task.manager.entity.Task;
import org.task.manager.dtos.TaskRequest;
import org.task.manager.repositories.TaskRepository;
import org.task.manager.services.TaskService;

import java.util.List;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;
    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks(){

        List<Task> tasks = taskRepository.findAll();

        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@Valid @RequestBody TaskRequest request, @PathVariable Long id){

        try{
            Task updatedTask = taskService.updateTask(request,id);
            return ResponseEntity.ok(updatedTask);
        }
        catch (EntityNotFoundException e)
        {
            return ResponseEntity.notFound().build();
        }
        catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @Valid TaskStatusUpdateRequest request){

        Task updatedTask = taskService.updateStatus(id,request.getStatus());

        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@Valid @RequestBody TaskRequest request, @PathVariable Long id)
    {
        try{
            taskService.deleteTask(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
