package planner.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class OneTimeTask extends Task {
    private LocalDate dueDate;
    private LocalTime dueTime;

    public OneTimeTask(
            String title,
            String category,
            String description,
            TaskPriority priority,
            LocalDate dueDate,
            LocalTime dueTime
    ) {
        super(title, category, description, priority);
        setDueDate(dueDate);
        this.dueTime = dueTime;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = Objects.requireNonNull(dueDate, "Data zakończenia (dueDate) nie może być null.");
    }

    public LocalTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalTime dueTime) {
        this.dueTime = dueTime;
    }

    @Override
    public String getScheduleSummary() {
        String timePart = (dueTime != null) ? " " + dueTime : "";
        return "termin: " + dueDate + timePart;
    }
}