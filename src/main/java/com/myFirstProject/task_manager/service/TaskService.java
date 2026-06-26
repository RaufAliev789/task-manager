package com.myFirstProject.task_manager.service;

import com.myFirstProject.task_manager.Task;
import com.myFirstProject.task_manager.TaskPriority;
import com.myFirstProject.task_manager.TaskStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
       private final Map<Long, Task> taskMap;
       private final AtomicLong idCounter;

    public TaskService() {
        taskMap = new HashMap<>();
        idCounter = new AtomicLong();
    }

    /// ///

       public Task getTaskById(Long id){
//        if(!taskMap.containsKey(id)){
//            throw new NoSuchElementException("Not found task by id = "  + id);
//        }
           return taskMap.get(id);
       }

       public List<Task> getAllTasks(){
           return taskMap.values().stream().toList();
       }

       public Task createTask(Task taskToCreate){
           if(taskToCreate.getId() != null){
               throw new IllegalArgumentException("Id must be empty");
           }
           if(taskToCreate.getStatus() != null){
               throw new IllegalArgumentException("Status must be empty");
           }

           var newTask = new Task(
                   idCounter.incrementAndGet(),
                   taskToCreate.getCreatorId(),
                   taskToCreate.getAssignedUserId(),
                   TaskStatus.CREATED,
                   taskToCreate.getCreateDateTime(),
                   taskToCreate.getDeadlineDate(),
                   TaskPriority.Low
           );
           taskMap.put(newTask.getId(), newTask);
           return newTask;
       }

       public Task updateTask(Long id, Task taskToUpdate){

       }


}
