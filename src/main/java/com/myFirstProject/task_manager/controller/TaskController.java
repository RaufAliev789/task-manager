package com.myFirstProject.task_manager.controller;

import com.myFirstProject.task_manager.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.myFirstProject.task_manager.service.TaskService;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping()
    public ResponseEntity<List<Task>> getAllTasks(){
        log.info("The method 'getAllTasks' started");
        List<Task> tasks =  taskService.getAllTasks();
        log.info("The method 'getAllTasks' successfully finished");
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id){
        log.info("The method 'getTaskById' started. id ={} ", id);
        try{
            Task getTask = taskService.getTaskById(id);
            log.info("The method 'getTaskById' finished successfully. id ={} ", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(getTask);
        }catch(NoSuchElementException e){
            log.info("The method 'getTaskById' finished unsuccessfully. id ={} not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }


    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody Task taskToCreate){
        log.info("Called 'createTask'");
        try{
            var createdTask = taskService.createTask(taskToCreate);
            log.info("Called 'createTask' successfully");
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(createdTask);
        }catch(IllegalArgumentException | IllegalStateException e){
            log.info("Called 'createTask' unsuccessfully");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }

    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id, @RequestBody Task taskToUpdate
    ){
        log.info("The method 'updateTask' started");
        try{
            var updatedTask = taskService.updateTask(id, taskToUpdate);
            log.info("Called successfully updateTask id = {}, taskToUpdate={}", id, taskToUpdate);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(updatedTask);

        }catch(NoSuchElementException e){
            log.info("Called unsuccessfully updateTask id = {}, taskToUpdate={}", id, taskToUpdate);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id){
        log.info("Called 'deleteTask': id = {}", id);
        try{
            taskService.deleteTask(id);
            log.info("Called successfully 'deleteTask': id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .build();
        }catch (NoSuchElementException e){
            log.info("Called unsuccessfully 'deleteTask': id = {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }
    @PostMapping("/{id}/in_progress")
    public ResponseEntity<Task> in_progressTask(@PathVariable Long id){
        try{
            var task = taskService.in_progressTask(id);
            log.info("Called successfully method 'in_progress': id = {}", id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(task);
        }catch(IllegalStateException | NoSuchElementException e){
            log.info("Called unsuccessfully method 'in_progress': id = {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .build();
        }
    }
}
