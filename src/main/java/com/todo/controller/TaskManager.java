package todoapp.controller;

import todoapp.model.Task;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> tasks;
    private final List<String> categories;

    public TaskManager() {
        tasks = new ArrayList<>();
        categories = new ArrayList<>(Arrays.asList("General", "Work", "Personal"));
    }

    public List<Task> getTasks() { return tasks; }

    public void addTask(Task task) {
        tasks.add(task);
        sortTasks();
    }

    public void removeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.remove(index);
        }
    }

    public void markTaskDone(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).setStatus("Completed");
            sortTasks();
        }
    }

    public void updateTask(int index, Task updatedTask) {
        if (index >= 0 && index < tasks.size()) {
            tasks.set(index, updatedTask);
            sortTasks();
        }
    }

    public List<String> getCategories() { return categories; }

    public void addCategory(String category) {
        if (!categories.contains(category)) {
            categories.add(category);
        }
    }

    // Sort: category -> priority -> completed last
    private void sortTasks() {
        Comparator<Task> comparator = Comparator
                .comparing(Task::getCategory)
                .thenComparing((Task t) -> {
                    switch (t.getPriority()) {
                        case "High": return 1;
                        case "Medium": return 2;
                        case "Low": return 3;
                        default: return 4;
                    }
                });
        tasks.sort(comparator);
    }

    // Search by title (case-insensitive)
    public List<Task> searchTasks(String query) {
        if (query == null || query.trim().isEmpty()) return new ArrayList<>(tasks);
        String lower = query.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}
