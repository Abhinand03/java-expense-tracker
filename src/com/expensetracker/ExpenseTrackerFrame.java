package com.expensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ExpenseTrackerFrame extends JFrame {
    private String username;
    private ExpenseManager expenseManager;
    private DefaultTableModel tableModel;
    private JTable expenseTable;
    private JLabel totalLabel;

    public ExpenseTrackerFrame(String username) {
        this.username = username;
        this.expenseManager = new ExpenseManager(username);

        setTitle("Expense Tracker - " + username);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Date", "Category", "Description", "Amount"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(expenseTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField descField = new JTextField(15);
        JTextField amountField = new JTextField(8);
        String[] categories = {"Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);

        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descField);
        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);

        JButton addBtn = new JButton("Add Expense");
        addBtn.setBackground(new Color(70, 130, 180));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> {
            try {
                String category = (String) categoryBox.getSelectedItem();
                String description = descField.getText().trim();
                double amount = Double.parseDouble(amountField.getText());

                if (description.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter description!");
                    return;
                }

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be positive!");
                    return;
                }

                expenseManager.addExpense(category, description, amount);
                loadExpenses();
                descField.setText("");
                amountField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount!");
            }
        });
        inputPanel.add(addBtn);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(220, 20, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteExpense());
        inputPanel.add(deleteBtn);

        bottomPanel.add(inputPanel, BorderLayout.NORTH);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalPanel.add(totalLabel);
        bottomPanel.add(totalPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        loadExpenses();
        setVisible(true);
    }

    private void loadExpenses() {
        tableModel.setRowCount(0);
        List<Expense> expenses = expenseManager.getExpenses();
        double total = 0;

        for (Expense exp : expenses) {
            tableModel.addRow(new Object[]{exp.date, exp.category, exp.description, String.format("$%.2f", exp.amount)});
            total += exp.amount;
        }

        totalLabel.setText(String.format("Total: $%.2f", total));
    }

    private void deleteExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this expense?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                expenseManager.deleteExpense(selectedRow);
                loadExpenses();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete!");
        }
    }

    private void logout() {
        new LoginFrame();
        dispose();
    }
}
