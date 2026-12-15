package planner.app;

import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import planner.domain.Task;
import planner.service.TaskService;

import java.util.List;
import java.util.Objects;

public class TaskListView {
    private final TaskService taskService;
    private final ConsoleUi ui;

    public TaskListView(TaskService taskService, ConsoleUi ui) {
        this.taskService = Objects.requireNonNull(taskService, "TaskService nie moze byc null.");
        this.ui = Objects.requireNonNull(ui, "ConsoleUi nie moze byc null.");
    }

    public void show() {
        List<Task> tasks = taskService.listAllTasks();
        AttributedStringBuilder header = buildTaskListHeader(tasks);

        String[] listActions = {
                "Sortuj zadania (wkrotce)",
                "Filtruj zadania (wkrotce)",
                "Usun zadanie po ID",
                "Edytuj zadanie (wkrotce)",
                "Powrot do menu glownego"
        };
        int action = ui.selectWithArrows("LISTA ZADAN I AKCJE", header, listActions);
        switch (action) {
            case 0, 1, 3 -> ui.printlnColored("Ta akcja zostanie podpieta w kolejnym kroku.", AttributedStyle.GREEN);
            case 2 -> deleteById();
            case 4 -> { }
        }
    }

    private void deleteById() {
        String id = ui.readLine("Podaj ID zadania do usuniecia: ");
        boolean removed = taskService.removeTask(id);
        if (removed) {
            ui.printlnColored("Usunieto zadanie: " + id, AttributedStyle.GREEN);
        } else {
            ui.printlnColored("Nie znaleziono zadania o ID: " + id, AttributedStyle.RED);
        }
    }

    private AttributedStringBuilder buildTaskListHeader(List<Task> tasks) {
        AttributedStringBuilder sb = new AttributedStringBuilder();
        sb.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN).bold());
        sb.append("Zadania (").append(String.valueOf(tasks.size())).append("):\n");

        if (tasks.isEmpty()) {
            sb.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW));
            sb.append("  Brak zadan w planerze.\n");
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                int color = ui.priorityColor(t.getPriority());

                sb.style(AttributedStyle.DEFAULT.foreground(color).bold());
                sb.append("  ")
                        .append(String.valueOf(i + 1))
                        .append(". [").append(String.valueOf(t.getId())).append("] ")
                        .append(String.valueOf(t.getTitle()))
                        .append(" | waga: ").append(String.valueOf(t.getPriority()));

                sb.style(AttributedStyle.DEFAULT.foreground(color));
                sb.append(" | kat.: ").append(String.valueOf(t.getCategory()))
                        .append(" | opis: ").append(String.valueOf(t.getDescription()))
                        .append("\n");
            }
        }
        return sb;
    }
}