package planner.app;

import org.jline.utils.AttributedStyle;
import planner.domain.OneTimeTask;
import planner.domain.Recurrence;
import planner.domain.RepeatableTask;
import planner.domain.Task;
import planner.domain.TaskPriority;
import planner.service.TaskService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class TaskCreationView {
    private final TaskService taskService;
    private final ConsoleUi ui;

    public TaskCreationView(TaskService taskService, ConsoleUi ui) {
        this.taskService = Objects.requireNonNull(taskService, "TaskService nie moze byc null.");
        this.ui = Objects.requireNonNull(ui, "ConsoleUi nie moze byc null.");
    }

    public void create() {
        int typeChoice = ui.selectWithArrows("TYP ZADANIA", new String[]{
                "Zadanie jednorazowe (OneTimeTask)",
                "Zadanie powtarzalne (RepeatableTask)",
                "Powrot"
        });
        if (typeChoice == 2) {
            return;
        }

        String title = ui.readLine("Nazwa zadania: ");
        String category = ui.readLine("Kategoria: ");
        String description = ui.readLine("Opis: ");
        TaskPriority priority = selectPriority();

        try {
            Task created;
            if (typeChoice == 0) {
                LocalDate dueDate = readDate("Data zakonczenia (RRRR-MM-DD): ");
                LocalTime dueTime = readTime("Godzina (GG:MM, puste jesli brak): ", true);
                created = new OneTimeTask(title, category, description, priority, dueDate, dueTime);
            } else {
                Recurrence recurrence = selectRecurrence();
                int day = readDayForRecurrence(recurrence);
                LocalTime time = readTime("Godzina w danym dniu (GG:MM): ", false);
                created = new RepeatableTask(title, category, description, priority, recurrence, day, time);
            }
            taskService.addTask(created);
            ui.printlnColored("Dodano zadanie o ID: " + created.getId(), AttributedStyle.GREEN);
        } catch (RuntimeException ex) {
            ui.printlnColored("Blad podczas tworzenia zadania: " + ex.getMessage(), AttributedStyle.RED);
        }
    }

    private TaskPriority selectPriority() {
        TaskPriority[] values = TaskPriority.values();
        String[] labels = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i].name();
        }
        int idx = ui.selectWithArrows("WAGA ZADANIA", labels);
        return values[idx];
    }

    private Recurrence selectRecurrence() {
        Recurrence[] values = Recurrence.values();
        String[] labels = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i].name();
        }
        int idx = ui.selectWithArrows("POWTARZALNOSC", labels);
        return values[idx];
    }

    private int readDayForRecurrence(Recurrence recurrence) {
        if (recurrence == Recurrence.DAILY) {
            ui.println("Dla DAILY dzien ustawiany jest automatycznie na 1.");
            return 1;
        }
        int min = 1;
        int max = (recurrence == Recurrence.WEEKLY) ? 7 : 31;
        while (true) {
            String raw = ui.readLine("Dzien (" + min + "-" + max + "): ");
            try {
                int val = Integer.parseInt(raw);
                if (val >= min && val <= max) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
            }
            ui.printlnColored("Podaj liczbe z zakresu " + min + ".." + max + ".", AttributedStyle.RED);
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String raw = ui.readLine(prompt);
            try {
                return LocalDate.parse(raw);
            } catch (Exception e) {
                ui.printlnColored("Niepoprawny format daty. Uzyj RRRR-MM-DD.", AttributedStyle.RED);
            }
        }
    }

    private LocalTime readTime(String prompt, boolean allowEmpty) {
        while (true) {
            String raw = ui.readLine(prompt);
            if (allowEmpty && raw.isEmpty()) {
                return null;
            }
            try {
                return LocalTime.parse(raw);
            } catch (Exception e) {
                ui.printlnColored("Niepoprawny format godziny. Uzyj GG:MM.", AttributedStyle.RED);
            }
        }
    }
}