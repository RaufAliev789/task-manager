package com.myFirstProject.task_manager.tasks;

import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public Task toDomain (TaskEntity task){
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

    public TaskEntity toEntity (Task task){
        return new TaskEntity(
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
