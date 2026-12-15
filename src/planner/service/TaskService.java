package planner.service;

import planner.domain.Task;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repozytorium (repository) nie może być null.");
    }

    public Task addTask(Task task) {
        Objects.requireNonNull(task, "Zadanie (task) nie może być null.");
        repository.save(task);
        return task;
    }

    public Optional<Task> getTaskById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identyfikator zadania (id) nie może być pusty.");
        }
        return repository.findById(id);
    }

    public List<Task> listAllTasks() {
        return repository.findAll();
    }

    public boolean removeTask(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identyfikator zadania (id) nie może być pusty.");
        }
        return repository.deleteById(id);
    }
}