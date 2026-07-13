package com.myFirstProject.task_manager.tasks;

public record TaskSearchFilter(
        Long creatorId,
        Long assignedUserId,
        Integer pageSize,
        Integer pageNumber
) {
}
