package com.example.financetracker.service;

import com.example.financetracker.db.ExpenseDao;
import com.example.financetracker.model.Expense;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.List;

public class FinanceTrackerService {

    private final ObservableList<Expense> expenses = FXCollections.observableArrayList();
    private final ExpenseDao dao = new ExpenseDao();

    public FinanceTrackerService() {
        reload();
    }

    public ObservableList<Expense> getExpenses() {
        return expenses;
    }

    public void reload() {
        expenses.clear();
        List<Expense> all = dao.findAll();
        expenses.addAll(all);
    }

    public void addExpense(LocalDate date, String description, String category, double amount) {
        Expense inserted = dao.insert(new Expense(description, amount, category, date));
        expenses.add(0, inserted); // add to top (since we order by newest first)
    }

    public void updateExpense(int id, LocalDate date, String description, String category, double amount) {
        Expense updated = new Expense(id, description, amount, category, date);
        dao.update(updated);

        // replace in list
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == id) {
                expenses.set(i, updated);
                break;
            }
        }
    }

    public void deleteExpense(int id) {
        dao.deleteById(id);
        expenses.removeIf(e -> e.getId() == id);
    }
}
