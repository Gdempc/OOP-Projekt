package planner.service;

import planner.domain.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    void save(Task task);

    Optional<Task> findById(String id);

    List<Task> findAll();

    boolean deleteById(String id);
}