package service;

import com.myFirstProject.task_manager.Task;
import com.myFirstProject.task_manager.TaskPriority;
import com.myFirstProject.task_manager.TaskStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


public class TaskService {
       private final Map<Long, Task> taskMap = Map.of(
              1L, new Task(
                       1L,
                       1L,
                       1L,
                       TaskStatus.CREATED,
                       LocalDate.now(),
                       LocalDate.now().plusDays(7),
                       TaskPriority.Low
               ),
               2L, new Task(
                       2L,
                       2L,
                       2L,
                       TaskStatus.IN_PROGRESS,
                       LocalDate.now(),
                       LocalDate.now().plusDays(9),
                       TaskPriority.Medium
               ),
               3L, new Task(
                       3L,
                       3L,
                       3L,
                       TaskStatus.DONE,
                       LocalDate.now(),
                       LocalDate.now().plusDays(12),
                       TaskPriority.High
               )
       );

       /// ///

       public Long getTaskById(Long id){
           return id;
       }

       public List<Task> getAllTasks(){
           return List.of(
                   new Task(
                           1L,
                           1L,
                           1L,
                           TaskStatus.CREATED,
                           LocalDate.now(),
                           LocalDate.now().plusDays(7),
                           TaskPriority.Low
                   ),
                   new Task(
                           2L,
                           2L,
                           2L,
                           TaskStatus.IN_PROGRESS,
                           LocalDate.now(),
                           LocalDate.now().plusDays(9),
                           TaskPriority.Medium
                   ),
                   new Task(
                           3L,
                           3L,
                           3L,
                           TaskStatus.DONE,
                           LocalDate.now(),
                           LocalDate.now().plusDays(12),
                           TaskPriority.High
                   )
           );
       }


}
