package com.myFirstProject.task_manager;

import lombok.Data;

import java.time.LocalDate;

@Data
public class Task {
    private Long id;
    private Long creatorId;
    private Long assignedUserId;
    private TaskStatus status;
    private LocalDate createDateTime;
    private LocalDate deadlineDate;
    private TaskPriority priority;

    public Task(Long id, Long creatorId,  Long assignedUserId, TaskStatus status, LocalDate createDateTime, LocalDate deadlineDate, TaskPriority priority) {
        this.id = id;
        this.deadlineDate = deadlineDate;
        this.priority = priority;
        this.createDateTime = createDateTime;
        this.status = status;
        this.assignedUserId = assignedUserId;
        this.creatorId = creatorId;
    }
}
