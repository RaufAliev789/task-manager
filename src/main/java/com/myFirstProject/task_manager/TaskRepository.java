package com.myFirstProject.task_manager;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
