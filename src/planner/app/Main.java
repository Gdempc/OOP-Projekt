package planner.app;

import planner.service.InMemoryTaskRepository;
import planner.service.TaskRepository;
import planner.service.TaskService;

public class Main {
    public static void main(String[] args) {
        TaskRepository repository = new InMemoryTaskRepository();
        TaskService taskService = new TaskService(repository);
        ConsoleMenu menu = new ConsoleMenu(taskService);
        menu.start();
    }
}