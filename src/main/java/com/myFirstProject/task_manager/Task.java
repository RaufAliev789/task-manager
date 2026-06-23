package com.myFirstProject.task_manager;

import lombok.Data;

import java.time.LocalDate;
@Data
public class Task {
    private Long id;
    private Long creatorId;
    private Long assignedUserId;
    private TaskStatus status;
    LocalDate createDateTime;
    LocalDate deadlineDate;
    private TaskPriority priority;

    public Task(Long id, Long assignedUserId, Long creatorId, TaskStatus status, LocalDate createDateTime, LocalDate deadlineDate, TaskPriority priority) {
        this.id = id;
        this.creatorId = creatorId;
        this.assignedUserId = assignedUserId;
        this.status = status;
        this.createDateTime = createDateTime;
        this.deadlineDate = deadlineDate;
        this.priority = priority;
    }

}

