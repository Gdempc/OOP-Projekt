package planner.service;

import planner.domain.Task;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<String, Task> tasksById = new LinkedHashMap<>();

    @Override
    public void save(Task task) {
        Objects.requireNonNull(task, "Zadanie (task) nie może być null.");
        tasksById.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(tasksById.get(id.trim()));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasksById.values());
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return tasksById.remove(id.trim()) != null;
    }
}