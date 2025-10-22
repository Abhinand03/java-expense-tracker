package com.expensetracker;

import javax.swing.SwingUtilities;

public class ExpenseTrackerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
