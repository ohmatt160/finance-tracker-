package com.example.financetracker.model;

import java.time.LocalDate;

/**
 * Compatibility alias for when the class was previously named 'hello'.
 */
public class hello extends Expense {
    public hello(String description, double amount, String category, LocalDate date) {
        super(description, amount, category, date);
    }
    public hello(int id, String description, double amount, String category, LocalDate date) {
        super(id, description, amount, category, date);
    }
}
