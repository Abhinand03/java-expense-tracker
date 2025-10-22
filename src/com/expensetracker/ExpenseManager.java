package com.expensetracker;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExpenseManager {
    private String username;
    private String expenseFile;
    private List<Expense> expenses;

    public ExpenseManager(String username) {
        this.username = username;
        this.expenseFile = username + "_expenses.txt";
        this.expenses = new ArrayList<>();
        loadExpenses();
    }

    public void addExpense(String category, String description, double amount) {
        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        Expense expense = new Expense(date, category, description, amount);
        expenses.add(expense);
        saveExpenses();
    }

    public void deleteExpense(int index) {
        if (index >= 0 && index < expenses.size()) {
            expenses.remove(index);
            saveExpenses();
        }
    }

    public List<Expense> getExpenses() {
        return expenses;
    }

    private void loadExpenses() {
        expenses.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(expenseFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    expenses.add(new Expense(parts[0], parts[1], parts[2], Double.parseDouble(parts[3])));
                }
            }
        } catch (IOException e) {
            // File may not exist initially
        }
    }

    private void saveExpenses() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(expenseFile))) {
            for (Expense exp : expenses) {
                writer.write(exp.date + "|" + exp.category + "|" + exp.description + "|" + exp.amount);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
