package com.taskmanager.repository;

import com.taskmanager.model.TaskCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskCardRepository extends JpaRepository<TaskCard, Long> {
    List<TaskCard> findByColumnIdOrderByPositionAsc(Long columnId);
}
