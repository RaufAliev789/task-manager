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
        if(!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found task by id = "  + id);
        }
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
            if (!taskMap.containsKey(id)){
                throw new NoSuchElementException("Not found task by id = " + id);
            }
            var task = taskMap.get(id);
            if(taskToUpdate.getStatus() == TaskStatus.DONE){
                throw new IllegalStateException("Cannot modify task with the status 'DONE': status =" + task.getStatus());
            }

           var updatedTask = new Task(
                   task.getId(),
                   taskToUpdate.getCreatorId(),
                   taskToUpdate.getAssignedUserId(),
                   taskToUpdate.getStatus(),
                   taskToUpdate.getCreateDateTime(),
                   taskToUpdate.getDeadlineDate(),
                   taskToUpdate.getPriority()
           );
            taskMap.put(task.getId(), updatedTask);
            return updatedTask;
       }

       public void deleteTask(Long id){
            if (!taskMap.containsKey(id)){
                throw new NoSuchElementException("Not found task by id = " + id);
            }
            taskMap.remove(id);
       }


    public Task in_progressTask(Long id) {
        if (!taskMap.containsKey(id)){
            throw new NoSuchElementException("Not found task by id = " + id);
        }

        var task = taskMap.get(id);

        var isConflict = isTaskConflict(task);
        if(isConflict){
            throw new IllegalStateException("Cannot modify status of the task due to conflict");
        }

        var in_progressTask = new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                TaskStatus.IN_PROGRESS,
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getPriority()
        );
        taskMap.put(task.getId(), in_progressTask);
        return in_progressTask;
    }

    private boolean isTaskConflict(Task task){//проверяем пересечения по датам(начало и конец)
        for(Task existingTask: taskMap.values()){
            if(task.getId().equals(existingTask.getId())){
                continue;
            }

            if(!task.getAssignedUserId().equals(existingTask.getAssignedUserId())){
                continue;
            }
            if(task.getCreateDateTime().isBefore(existingTask.getDeadlineDate())
                && existingTask.getCreateDateTime().isBefore(task.getDeadlineDate())){
                    return true;
            }
        }
        return false;
    }
}
