package com.todo;

import todoapp.view.TodoAppUI;

public class MainApp {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new TodoAppUI().setVisible(true));
    }
}
