package todoapp.view;

import todoapp.controller.TaskManager;
import todoapp.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class TodoAppUI extends JFrame {

    private final TaskManager taskManager;
    private final JTable taskTable;
    private TaskTableModel tableModel;

    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JComboBox<String> categoryDropdown;
    private final JTextField addCategoryField;
    private final JButton addCategoryButton;
    private final JComboBox<String> priorityDropdown;
    private final JButton doneButton;
    private final JTextField searchField;

    public TodoAppUI() {
        taskManager = new TaskManager();

        setTitle("TODO List Application");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.decode("#F4F5F7"));
        inputPanel.setBorder(new EmptyBorder(30, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(mainFont);
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(titleLabel, gbc);

        titleField = new JTextField();
        gbc.gridx = 1;
        inputPanel.add(titleField, gbc);

        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(mainFont);
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(descLabel, gbc);

        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        gbc.gridx = 1;
        gbc.gridy = 1;
        inputPanel.add(new JScrollPane(descriptionArea), gbc);

        // Category
        JLabel catLabel = new JLabel("Category:");
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(catLabel, gbc);

        categoryDropdown = new JComboBox<>(taskManager.getCategories().toArray(new String[0]));
        gbc.gridx = 1;
        inputPanel.add(categoryDropdown, gbc);

        // Priority
        JLabel priorityLabel = new JLabel("Priority:");
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(priorityLabel, gbc);

        priorityDropdown = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        gbc.gridx = 1;
        inputPanel.add(priorityDropdown, gbc);

        // Add Category (Secondary / Red)
        addCategoryButton = new JButton("Add Category");
        addCategoryButton.setBackground(Color.decode("#DC2626"));
        addCategoryButton.setForeground(Color.WHITE);
        addCategoryButton.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4;
        inputPanel.add(addCategoryButton, gbc);

        addCategoryField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 4;
        inputPanel.add(addCategoryField, gbc);

        // Action Buttons
        JButton addTaskButton = new JButton("Add Task");
        JButton deleteTaskButton = new JButton("Delete");
        doneButton = new JButton("Done");
        JButton updateButton = new JButton("Update");
        JButton searchButton = new JButton("Search");
        searchField = new JTextField(15);

        // Button Colors
        Color primaryBlue = Color.decode("#2563EB");
        Color secondaryRed = Color.decode("#DC2626");

        addTaskButton.setBackground(primaryBlue);
        addTaskButton.setForeground(Color.WHITE);
        doneButton.setBackground(primaryBlue);
        doneButton.setForeground(Color.WHITE);
        updateButton.setBackground(primaryBlue);
        updateButton.setForeground(Color.WHITE);
        searchButton.setBackground(primaryBlue);
        searchButton.setForeground(Color.WHITE);

        deleteTaskButton.setBackground(secondaryRed);
        deleteTaskButton.setForeground(Color.WHITE);

        // Remove focus painting
        addTaskButton.setFocusPainted(false);
        doneButton.setFocusPainted(false);
        updateButton.setFocusPainted(false);
        searchButton.setFocusPainted(false);
        deleteTaskButton.setFocusPainted(false);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addTaskButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteTaskButton);
        buttonPanel.add(doneButton);
        buttonPanel.add(new JLabel("Search:"));
        buttonPanel.add(searchField);
        buttonPanel.add(searchButton);
        buttonPanel.setBackground(Color.decode("#F4F5F7"));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        inputPanel.add(buttonPanel, gbc);

        add(inputPanel, BorderLayout.NORTH);

        // Task Table
        tableModel = new TaskTableModel(taskManager.getTasks());
        taskTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                Task t = taskManager.getTasks().get(row);
                // Priority + Completed color coding
                if (t.getStatus().equals("Completed")) c.setBackground(Color.decode("#D1FAE5"));
                else switch (t.getPriority()) {
                    case "High" -> c.setBackground(Color.decode("#FEE2E2"));
                    case "Medium" -> c.setBackground(Color.decode("#DBEAFE"));
                    case "Low" -> c.setBackground(Color.decode("#FEF9C3"));
                }
                return c;
            }
        };
        taskTable.setRowHeight(28);
        taskTable.setFont(mainFont);
        add(new JScrollPane(taskTable), BorderLayout.CENTER);

        // --- Action Listeners ---
        addTaskButton.addActionListener(e -> addTask());
        addCategoryButton.addActionListener(e -> addCategory());
        deleteTaskButton.addActionListener(e -> deleteTask());
        doneButton.addActionListener(e -> markTaskDone());
        updateButton.addActionListener(e -> updateTask());
        searchButton.addActionListener(e -> searchTasks());

        // Click description → new window
        taskTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = taskTable.rowAtPoint(e.getPoint());
                int col = taskTable.columnAtPoint(e.getPoint());
                if (col == 1 && row >= 0) showDescriptionWindow(taskManager.getTasks().get(row));
            }
        });
    }

    private void showDescriptionWindow(Task task) {
        JFrame frame = new JFrame("Task Details");
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(this);
        frame.setLayout(new GridLayout(6, 1, 5, 5));
        frame.add(new JLabel("Title: " + task.getTitle()));
        frame.add(new JLabel("Description: " + task.getDescription()));
        frame.add(new JLabel("Category: " + task.getCategory()));
        frame.add(new JLabel("Priority: " + task.getPriority()));
        frame.add(new JLabel("Date: " + task.getDate()));
        frame.add(new JLabel("Status: " + task.getStatus()));
        frame.setVisible(true);
    }

    private void addCategory() {
        String newCat = addCategoryField.getText().trim();
        if (!newCat.isEmpty() && !taskManager.getCategories().contains(newCat)) {
            taskManager.addCategory(newCat);
            categoryDropdown.addItem(newCat);
            addCategoryField.setText("");
        }
    }

    private void addTask() {
        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();
        String cat = (String) categoryDropdown.getSelectedItem();
        String priority = (String) priorityDropdown.getSelectedItem();
        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Title and Description");
            return;
        }
        Task task = new Task(title, desc, cat, LocalDate.now().toString(), "Pending", priority);
        taskManager.addTask(task);
        refreshTable();
    }

    private void deleteTask() {
        int row = taskTable.getSelectedRow();
        if (row >= 0) {
            taskManager.removeTask(row);
            refreshTable();
        }
    }

    private void markTaskDone() {
        int row = taskTable.getSelectedRow();
        if (row >= 0) {
            taskManager.markTaskDone(row);
            refreshTable();
        }
    }

    private void updateTask() {
        int row = taskTable.getSelectedRow();
        if (row >= 0) {
            Task old = taskManager.getTasks().get(row);
            JTextField newTitle = new JTextField(old.getTitle());
            JTextArea newDesc = new JTextArea(old.getDescription(), 3, 20);
            JComboBox<String> newCat = new JComboBox<>(taskManager.getCategories().toArray(new String[0]));
            newCat.setSelectedItem(old.getCategory());
            JComboBox<String> newPri = new JComboBox<>(new String[]{"High", "Medium", "Low"});
            newPri.setSelectedItem(old.getPriority());

            JPanel panel = new JPanel(new GridLayout(4, 2));
            panel.add(new JLabel("Title:")); panel.add(newTitle);
            panel.add(new JLabel("Description:")); panel.add(new JScrollPane(newDesc));
            panel.add(new JLabel("Category:")); panel.add(newCat);
            panel.add(new JLabel("Priority:")); panel.add(newPri);

            int res = JOptionPane.showConfirmDialog(this, panel, "Update Task", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                old.setTitle(newTitle.getText());
                old.setDescription(newDesc.getText());
                old.setCategory((String)newCat.getSelectedItem());
                old.setPriority((String)newPri.getSelectedItem());
                taskManager.updateTask(row, old);
                refreshTable();
            }
        }
    }

    private void searchTasks() {
        String query = searchField.getText().trim();
        List<Task> result = taskManager.searchTasks(query);
        tableModel = new TaskTableModel(result);
        taskTable.setModel(tableModel);
    }

    private void refreshTable() {
        tableModel.fireTableDataChanged();
        taskTable.repaint();
    }
}
