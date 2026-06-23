package com.myFirstProject.task_manager.controller;

import com.myFirstProject.task_manager.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import com.myFirstProject.task_manager.service.TaskService;

import java.util.List;

@RestController
public class TaskController {
    private final TaskService taskService;
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getAllTasks(){
        log.info("The method 'getAllTasks' started");
        List<Task> tasks =  taskService.getAllTasks();
        log.info("The method 'getAllTasks' successfully finished");
        return ResponseEntity.status(HttpStatus.OK)
                .body(taskService.getAllTasks());
    }

    @GetMapping("/tasks/{id}")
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
}
