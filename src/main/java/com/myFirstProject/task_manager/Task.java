package com.myFirstProject.task_manager;

import java.time.LocalDate;

public class Task {
    private Long id;
    private Long creatorId;
    private Long assignedUserId;
    private TaskStatus status;
    LocalDate createDateTime;
    LocalDate deadlineDate;
    private TaskPriority priority;
}
