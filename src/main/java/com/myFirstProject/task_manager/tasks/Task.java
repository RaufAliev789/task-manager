package com.myFirstProject.task_manager.tasks;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Task {
    @Null
    private Long id;

    @NotNull
    private Long creatorId;

    @NotNull
    private Long assignedUserId;
    private TaskStatus status;

    @FutureOrPresent
    @NotNull
    LocalDate createDateTime;

    @NotNull
    @Future
    LocalDate deadlineDate;

    @NotNull
    private TaskPriority priority;
}

