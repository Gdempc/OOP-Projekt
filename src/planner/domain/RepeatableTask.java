package planner.domain;

import java.time.LocalTime;
import java.util.Objects;

public class RepeatableTask extends Task {
    private Recurrence recurrence;
    private int day;
    private LocalTime time;

    public RepeatableTask(
            String title,
            String category,
            String description,
            TaskPriority priority,
            Recurrence recurrence,
            int day,
            LocalTime time
    ) {
        super(title, category, description, priority);
        setSchedule(recurrence, day);
        setTime(time);
    }

    public void setSchedule(Recurrence recurrence, int day) {
        Recurrence validRecurrence = Objects.requireNonNull(
                recurrence,
                "Częstotliwość powtarzania (recurrence) nie może być null."
        );
        int validDay = validateDayForRecurrence(validRecurrence, day);
        this.recurrence = validRecurrence;
        this.day = validDay;
    }

    private int validateDayForRecurrence(Recurrence recurrence, int day) {
        return switch (recurrence) {
            case DAILY -> 1;
            case WEEKLY -> {
                if (day < 1 || day > 7) {
                    throw new IllegalArgumentException(
                            "Dla WEEKLY dzień (day) musi mieścić się w zakresie od 1 do 7."
                    );
                }
                yield day;
            }
            case MONTHLY -> {
                if (day < 1 || day > 31) {
                    throw new IllegalArgumentException(
                            "Dla MONTHLY dzień (day) musi mieścić się w zakresie od 1 do 31."
                    );
                }
                yield day;
            }
        };
    }

    public Recurrence getRecurrence() {
        return recurrence;
    }

    public int getDay() {
        return day;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = Objects.requireNonNull(time, "Godzina zadania powtarzalnego (time) nie może być null.");
    }

    @Override
    public String getScheduleSummary() {
        return String.format("cykl: %s (dzień: %d, godz.: %s)", recurrence, day, time);
    }
}