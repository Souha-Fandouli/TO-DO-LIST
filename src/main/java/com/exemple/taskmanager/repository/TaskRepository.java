package com.exemple.taskmanager.repository;

import com.exemple.taskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByCompleted(Boolean completed);
    List<Task> findByTitleContainingIgnoreCase(String title);
    List<Task> findByTitleContainingIgnoreCaseAndCompleted(String title, Boolean completed);
}