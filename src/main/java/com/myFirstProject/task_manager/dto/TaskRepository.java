package com.myFirstProject.task_manager.dto;

import com.myFirstProject.task_manager.tasks.TaskEntity;
import com.myFirstProject.task_manager.tasks.TaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
//    List<Task> findAllByStatusIs(TaskStatus status);

//    @Query("SELECT t FROM TaskEntity t WHERE t.status = :status")
//    List<TaskEntity> findAllByStatusIs(TaskStatus status);

    @Modifying
    @Query("""
            UPDATE TaskEntity t 
            SET t.status = :status
            WHERE t.id = :id     
            """)

      void setStatus(
              @Param("id") Long id,
              @Param("status") TaskStatus taskStatus
      );


    @Query("""
           SELECT t.id FROM TaskEntity t
                WHERE t.assignedUserId = :assignedUserId
                  AND t.createDateTime < :deadlineDate
                  AND :createDateTime < t.deadlineDate
                  AND t.status = :status           
                  AND (SELECT COUNT(e.id) FROM TaskEntity e
                        WHERE e.assignedUserId = :assignedUserId
                          AND e.status = :status
                       ) < 5   
           """)
    List<Long> findConflictTaskIds(
            @Param("assignedUserId") Long assignedUserId,
            @Param("createDateTime") LocalDate createDateTime,
            @Param("deadlineDate") LocalDate deadlineDate,
            @Param("status") TaskStatus status
    );

    @Query("""
            SELECT t FROM TaskEntity t
            WHERE (:creatorId IS NULL OR t.creatorId = :creatorId)
            AND (:assignedUserId IS NULL OR t.assignedUserId = :assignedUserId)
            """)
    List<TaskEntity> searchAllByFilter(
            @Param("creatorId") Long creatorId,
            @Param("assignedUserId") Long assignedUserId,
            Pageable pageable
    );
}
