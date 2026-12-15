package planner.app;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.AttributedStyle;
import planner.service.TaskService;

import java.io.IOException;
import java.util.Objects;

public class ConsoleMenu {
    private static final String[] MAIN_OPTIONS = {
            "Wyswietlenie zadan",
            "Dodanie zadania",
            "Wyeksportuj zadania (CSV)",
            "Wyswietlanie zadan w czasie rzeczywistym (symulacja dnia)",
            "Wyjscie"
    };

    private final TaskService taskService;

    public ConsoleMenu(TaskService taskService) {
        this.taskService = Objects.requireNonNull(taskService, "TaskService nie moze byc null.");
    }

    public void start() {
        try (Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build()) {

            terminal.enterRawMode();
            ConsoleUi ui = new ConsoleUi(terminal);

            TaskListView listView = new TaskListView(taskService, ui);
            TaskCreationView creationView = new TaskCreationView(taskService, ui);
            TaskExportView exportView = new TaskExportView(taskService, ui);
            DaySimulationView simulationView = new DaySimulationView(taskService, ui);

            boolean running = true;
            while (running) {
                int choice = ui.selectWithArrows("PLANER ZADAN - MENU GLOWNE", MAIN_OPTIONS);
                switch (choice) {
                    case 0 -> listView.show();
                    case 1 -> creationView.create();
                    case 2 -> exportView.exportCsv();
                    case 3 -> simulationView.simulate();
                    case 4 -> {
                        running = false;
                        ui.printlnColored("Zamykanie aplikacji...", AttributedStyle.RED);
                    }
                    default -> ui.printlnColored("Nieznana opcja.", AttributedStyle.RED);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Blad obslugi terminala JLine.", e);
        }
    }
}