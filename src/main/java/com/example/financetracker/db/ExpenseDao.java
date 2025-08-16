package com.example.financetracker.db;

import com.example.financetracker.model.Expense;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDao {

    public List<Expense> findAll() {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT id, date, description, category, amount FROM expenses ORDER BY date DESC, id DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDate date = LocalDate.parse(rs.getString("date"));
                String desc = rs.getString("description");
                String cat = rs.getString("category");
                double amt = rs.getDouble("amount");
                list.add(new Expense(id, desc, amt, cat, date));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load expenses", e);
        }
        return list;
    }

    public Expense insert(Expense e) {
        String sql = "INSERT INTO expenses (date, description, category, amount) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getDate().toString());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getCategory());
            ps.setDouble(4, e.getAmount());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = -1;
                if (keys.next()) {
                    id = keys.getInt(1);
                }
                return new Expense(id, e.getDescription(), e.getAmount(), e.getCategory(), e.getDate());
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to insert expense", ex);
        }
    }

    public void update(Expense e) {
        String sql = "UPDATE expenses SET date=?, description=?, category=?, amount=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getDate().toString());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getCategory());
            ps.setDouble(4, e.getAmount());
            ps.setInt(5, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to update expense", ex);
        }
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM expenses WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to delete expense", ex);
        }
    }
}
