package org.task.manager.controllers;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.task.manager.dtos.TaskFilterRequest;
import org.task.manager.dtos.TaskStatusUpdateRequest;
import org.task.manager.entity.Task;
import org.task.manager.dtos.TaskRequest;
import org.task.manager.enums.Priority;
import org.task.manager.enums.TaskStatus;
import org.task.manager.repositories.TaskRepository;
import org.task.manager.services.TaskService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/task")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

//    GET /api/tasks/filter?status=IN_PROGRESS&priority=HIGH&page=0&size=5
//    GET /api/tasks/filter?dueDateFrom=2023-12-01&dueDateTo=2023-12-31
//    GET /api/tasks/filter?status=COMPLETED&priority=MEDIUM&dueDateFrom=2023-12-01&sort=priority,desc
    /*
        {
  "content": [
                {
                  "id": 1,
                  "title": "Fix authentication bug",
                  "status": "IN_PROGRESS",
                  "priority": "HIGH",
                  "dueDate": "2023-12-15T10:00:00"
                }
              ],
              "pageable": {
                "pageNumber": 0,
                "pageSize": 5,
                "sort": {
                  "sorted": true,
                  "unsorted": false,
                  "empty": false
                }
              },
              "totalPages": 3,
              "totalElements": 12,
              "last": false
           }

     */
    @GetMapping
    public ResponseEntity<Page<Task>> getAllTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dueDate,asc") String[] sort
    ){

        TaskFilterRequest filterRequest = new TaskFilterRequest();
        filterRequest.setTaskStatus(status);
        filterRequest.setPriority(priority);
        filterRequest.setDueDateTo(dueDateTo);
        filterRequest.setDueDateFrom(dueDateFrom);


        Pageable pageable = PageRequest.of(page,size, (sort[1].equals("asc")) ? Sort.by(sort[0]).ascending() : Sort.by(sort[0]).descending());
        Page<Task> tasks =  taskService.getFilteredTask(filterRequest,pageable);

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
