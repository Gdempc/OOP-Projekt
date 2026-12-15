package planner.app;

import org.jline.utils.AttributedStyle;
import planner.service.TaskService;

import java.util.Objects;

public class DaySimulationView {
    private final TaskService taskService;
    private final ConsoleUi ui;

    public DaySimulationView(TaskService taskService, ConsoleUi ui) {
        this.taskService = Objects.requireNonNull(taskService, "TaskService nie moze byc null.");
        this.ui = Objects.requireNonNull(ui, "ConsoleUi nie moze byc null.");
    }

    public void simulate() {
        ui.printlnColored(
                "Symulacja dnia w czasie rzeczywistym (zadan: " + taskService.listAllTasks().size() + ") zostanie podpieta w kolejnym kroku.",
                AttributedStyle.GREEN
        );
    }
}