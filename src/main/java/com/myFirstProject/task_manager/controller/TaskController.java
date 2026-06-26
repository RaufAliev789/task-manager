package com.myFirstProject.task_manager.controller;

import com.myFirstProject.task_manager.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.myFirstProject.task_manager.service.TaskService;

import java.util.List;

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
        Task task = taskService.getTaskById(id);

        if(task == null){
            log.info("The id ={}", id + " is not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(taskService.getTaskById(id));
        }

        log.info("The method 'getTaskById' successfully finished. id ={} ", id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getTaskById(id));
    }

    @PostMapping()
    public ResponseEntity<Task> createTask(@RequestBody Task taskToCreate){
        log.info("Called 'createTask'");

        log.info("Called 'createTask' successfully");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(taskToCreate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable("id") Long id, @RequestBody Task taskToUpdate
    ){
        log.info("Called updateTask id = {}, taskToUpdate={}", id, taskToUpdate);
        var updatedTask = taskService.updateTask(id, taskToUpdate);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updatedTask);
    }
}
