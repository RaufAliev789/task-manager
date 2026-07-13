package com.myFirstProject.task_manager.service;

import com.myFirstProject.task_manager.dto.TaskRepository;
import com.myFirstProject.task_manager.tasks.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

   public Task getTaskById(Long id){
        TaskEntity taskEntity = repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException(
                        "Not found task by id = "  + id
                ));

       return mapper.toDomain(taskEntity);
   }

   public List<Task> searchAllByFilter(TaskSearchFilter filter)
   {
        int pageSize = filter.pageSize() != null
                ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null
                ? filter.pageNumber() : 0;

        var pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        List<TaskEntity> allEntities = repository.searchAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                pageable
        );

       return allEntities.stream()
               .map(mapper::toDomain)
               .toList();
   }

   public Task createTask(Task taskToCreate){
       if(taskToCreate.getStatus() != null){
           throw new IllegalStateException("Status must be empty");
       }

       if(!taskToCreate.getDeadlineDate().isAfter(taskToCreate.getCreateDateTime())){
           throw new IllegalArgumentException("Start day must be at least 1 day earlier than end date");
       }

       if(taskToCreate.getAssignedUserId() == null || taskToCreate.getCreatorId()== null ){
           throw new IllegalArgumentException("AssignedUserId and creatorId must exist");
       }

       var entityToSave = mapper.toEntity(taskToCreate);
       entityToSave.setStatus(TaskStatus.CREATED);

       var savedEntity = repository.save(entityToSave);

       return mapper.toDomain(savedEntity);
   }

   public Task updateTask(Long id, Task taskToUpdate){
        var taskEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found task by id = " + id));

        if(taskEntity.getStatus() != TaskStatus.CREATED){
            throw new IllegalStateException("Cannot modify task because status is not 'CREATED'. status = " + taskEntity.getStatus());
        }

       if(!taskToUpdate.getDeadlineDate().isAfter(taskToUpdate.getCreateDateTime())){
           throw new IllegalArgumentException("Start day must be at least 1 day earlier than end date");
       }

       var taskToSave = mapper.toEntity(taskToUpdate);
       taskToSave.setStatus(taskEntity.getStatus());
       taskToSave.setId(taskEntity.getId());

        var updatedTask = repository.save(taskToSave);

        return mapper.toDomain(updatedTask);
   }

   @Transactional
   public void complete(Long id){
        var task = repository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Not found task with id " + id));


       if(task.getAssignedUserId() == null || task.getCreatorId() == null){
           throw new EntityNotFoundException("assignedUserId must exist");
       }

        if(task.getStatus().equals(TaskStatus.CREATED)){
            throw new IllegalStateException("Cannot complete the task with status: " + task.getStatus() + ". Contact with manager");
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

        var isConflict = isTaskConflict(
                taskEntity.getAssignedUserId(),
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadlineDate()
        );
        if(isConflict){
            throw new IllegalStateException("Cannot modify status of the task due to conflict");
        }

        taskEntity.setStatus(TaskStatus.IN_PROGRESS);
        repository.save(taskEntity);

        return mapper.toDomain(taskEntity);
    }

    private boolean isTaskConflict(Long assignedUserId, LocalDate createDateTime, LocalDate deadlineDate){
        List<Long> conflictingIds = repository.findConflictTaskIds(
                assignedUserId,
                createDateTime,
                deadlineDate,
                TaskStatus.IN_PROGRESS
        );

        if (conflictingIds.isEmpty()){
            return false;
        }
        log.info("Conflict with ids = {}", conflictingIds);
        return true;
    }

}
