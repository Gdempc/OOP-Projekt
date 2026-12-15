package planner.domain;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public abstract class Task {
    private static final AtomicLong ID_SEQUENCE = new AtomicLong(0);

    private final String id;
    private String title;
    private String category;
    private String description;
    private TaskPriority priority;
    private boolean completed;

    public abstract String getScheduleSummary();

    protected Task(
            String title,
            String category,
            String description,
            TaskPriority priority
    ) {
        this.id = generateNextId();
        setTitle(title);
        setCategory(category);
        setDescription(description);
        setPriority(priority);
        this.completed = false;
    }

    private static String generateNextId() {
        return "TSK-" + ID_SEQUENCE.incrementAndGet();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Nazwa zadania (title) nie może być pusta.");
        }
        this.title = title.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Kategoria zadania nie może być pusta.");
        }
        this.category = category.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = Objects.requireNonNull(priority, "Waga zadania (priority) nie może być null.");
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String toConsoleString() {
        String status = completed ? "[GOTOWE]" : "[DO ZROBIENIA]";
        String descPart = description.isBlank() ? "" : " | opis: " + description;
        return String.format(
                "%s %s [%s] | kat.: %s | waga: %s | %s%s",
                status,
                id,
                title,
                category,
                priority,
                getScheduleSummary(),
                descPart
        );
    }

    @Override
    public String toString() {
        return toConsoleString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task task)) return false;
        return id.equals(task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
