package com.myFirstProject.task_manager.controller;

import com.myFirstProject.task_manager.service.TaskService;
import com.myFirstProject.task_manager.tasks.Task;
import com.myFirstProject.task_manager.tasks.TaskSearchFilter;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id){
        log.info("The method 'getTaskById' started. id ={} ", id);
        Task getTask = taskService.getTaskById(id);
        log.info("The method 'getTaskById' finished successfully. id ={} ", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(getTask);
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks(
            @RequestParam(name = "creatorId", required = false) Long creatorId,
            @RequestParam(name = "assignedUserId", required = false) Long assignedUserId,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber
    ){
        log.info("The method 'getAllTasks' started");
        var filter = new TaskSearchFilter(
                creatorId,
                assignedUserId,
                pageSize,
                pageNumber
        );
        taskService.searchAllByFilter(filter);
        log.info("The method 'getAllTasks' successfully finished");
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.searchAllByFilter(filter));
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody @Valid Task taskToCreate){
        log.info("The method 'createTask' started");

        var createdTask = taskService.createTask(taskToCreate);

        log.info("The method 'createTask' finished successfully");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id, @RequestBody @Valid Task taskToUpdate
    ){
        log.info("The method 'updateTask' started");
        var updatedTask = taskService.updateTask(id, taskToUpdate);
        log.info("Called successfully updateTask id = {}, taskToUpdate={}", id, taskToUpdate);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updatedTask);

    }

    @DeleteMapping("/{id}/complete")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id){
        log.info("Called 'deleteTask': id = {}", id);
        taskService.complete(id);
        log.info("Called successfully 'deleteTask': id = {}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .build();
    }
    @PostMapping("/{id}/start")
    public ResponseEntity<Task> start(@PathVariable Long id){
        var task = taskService.in_progressTask(id);
        log.info("Called successfully method 'in_progress': id = {}", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(task);
    }
}
