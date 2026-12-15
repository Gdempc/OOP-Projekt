package planner.app;

import org.jline.utils.AttributedStyle;
import planner.service.TaskService;

import java.util.Objects;

public class TaskExportView {
    private final TaskService taskService;
    private final ConsoleUi ui;

    public TaskExportView(TaskService taskService, ConsoleUi ui) {
        this.taskService = Objects.requireNonNull(taskService, "TaskService nie moze byc null.");
        this.ui = Objects.requireNonNull(ui, "ConsoleUi nie moze byc null.");
    }

    public void exportCsv() {
        ui.printlnColored(
                "Eksport do CSV (zadan: " + taskService.listAllTasks().size() + ") zostanie podpiety w kolejnym kroku.",
                AttributedStyle.GREEN
        );
    }
}