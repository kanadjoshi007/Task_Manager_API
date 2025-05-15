package org.task.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.task.manager.entity.Task;

public interface TaskRepository extends JpaRepository<Task,Long> {
}
