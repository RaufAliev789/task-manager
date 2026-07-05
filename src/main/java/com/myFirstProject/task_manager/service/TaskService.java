package com.myFirstProject.task_manager.service;

import com.myFirstProject.task_manager.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /// ///

       public Task getTaskById(Long id){
            TaskEntity taskEntity = repository.findById(id)
                    .orElseThrow( () -> new EntityNotFoundException(
                            "Not found task by id ="  + id
                    ));

           return toDomainTask(taskEntity);
       }

       public List<Task> getAllTasks(){
            List<TaskEntity> allEntities = repository.findAll();

           return allEntities.stream()
                   .map(this::toDomainTask)
                   .toList();
       }

       public Task createTask(Task taskToCreate){
           if(taskToCreate.getId() != null){
               throw new IllegalArgumentException("Id must be empty");
           }
           if(taskToCreate.getStatus() != null){
               throw new IllegalStateException("Status must be empty");
           }

           var entityToSave = new TaskEntity(
                   null,
                   taskToCreate.getCreatorId(),
                   taskToCreate.getAssignedUserId(),
                   TaskStatus.CREATED,
                   taskToCreate.getCreateDateTime(),
                   taskToCreate.getDeadlineDate(),
                   taskToCreate.getPriority()
           );

           var savedEntity = repository.save(entityToSave);

           return toDomainTask(savedEntity);
       }

       public Task updateTask(Long id, Task taskToUpdate){
            var taskEntity = repository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));

            if(taskEntity.getStatus() != TaskStatus.CREATED){
                throw new EntityNotFoundException("Cannot modify task because status is not 'CREATED'. status = " + taskEntity.getStatus());
            }

           var taskToSave = new TaskEntity(
                   taskEntity.getId(),
                   taskToUpdate.getCreatorId(),
                   taskToUpdate.getAssignedUserId(),
                   taskEntity.getStatus(),
                   taskToUpdate.getCreateDateTime(),
                   taskToUpdate.getDeadlineDate(),
                   taskToUpdate.getPriority()
           );

            var updatedTask = repository.save(taskToSave);

            return toDomainTask(updatedTask);
       }

       @Transactional
       public void doneTask(Long id){
            if (!repository.existsById(id)){
                throw new EntityNotFoundException("Not found task by id = " + id);
            }
            repository.setStatus(id, TaskStatus.DONE);
            log.info("Successfully done task: id = {}", id);
       }


    public Task in_progressTask(Long id) {
        var taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id"));

        if(taskEntity.getAssignedUserId() == null){
            throw new EntityNotFoundException("assignedUserId must exist");
        }

        if(taskEntity.getStatus() != TaskStatus.CREATED){
            throw new EntityNotFoundException("Cannot modify status " + taskEntity.getStatus() + "to status IN_PROGRESS");
        }

        var isConflict = isTaskConflict(taskEntity);
        if(isConflict){
            throw new IllegalStateException("Cannot modify status of the task due to conflict");
        }

        taskEntity.setStatus(TaskStatus.IN_PROGRESS);
        repository.save(taskEntity);

        return toDomainTask(taskEntity);
    }

    private boolean isTaskConflict(TaskEntity task){//проверяем пересечения по датам(начало и конец)
        var allTasks = repository.findAll();

        var activeTaskCount = 0;

        for(TaskEntity existingTask: allTasks){
            if(task.getId().equals(existingTask.getId())){
                continue;
            }

            if(!task.getAssignedUserId().equals(existingTask.getAssignedUserId())){
                continue;
            }

            if(!existingTask.getStatus().equals(TaskStatus.IN_PROGRESS)){
                continue;
            }

            activeTaskCount++;

            if(activeTaskCount >= 5){
                return true;
            }

            if(task.getCreateDateTime().isBefore(existingTask.getDeadlineDate())
                && existingTask.getCreateDateTime().isBefore(task.getDeadlineDate())){
                    return true;
            }
        }
        return false;
    }

    private Task toDomainTask (TaskEntity task){
        return new Task(
                task.getId(),
                task.getCreatorId(),
                task.getAssignedUserId(),
                task.getStatus(),
                task.getCreateDateTime(),
                task.getDeadlineDate(),
                task.getPriority()
        );
    }
}
