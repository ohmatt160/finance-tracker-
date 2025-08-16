package com.example.financetracker;

import com.example.financetracker.db.Database;
import com.example.financetracker.model.Expense;
import com.example.financetracker.service.FinanceTrackerService;
import com.example.financetracker.util.CsvExporter;
import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.text.DecimalFormat;
import java.time.LocalDate;

public class MainApp extends Application {

    private final FinanceTrackerService service = new FinanceTrackerService();
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    @Override
    public void start(Stage stage) {
        stage.setTitle("Finance Tracker");

        // Ensure DB exists
        Database.init();

        // --- Form controls
        DatePicker dateField = new DatePicker(LocalDate.now());
        TextField descField = new TextField();
        descField.setPromptText("e.g., Lunch");
        TextField amountField = new TextField();
        amountField.setPromptText("e.g., 2500");
        ComboBox<String> categoryField = new ComboBox<>();
        categoryField.getItems().addAll("Food", "Transport", "Bills", "Shopping", "Health", "Education", "Other");
        categoryField.setEditable(false);
        categoryField.setValue("Food");

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update Selected");
        Button deleteBtn = new Button("Delete Selected");
        Button exportBtn = new Button("Export CSV");

        // --- Table
        TableView<Expense> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Expense, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Expense, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Expense, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Expense, Double> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amtCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(money.format(value));
                }
            }
        });

        table.getColumns().addAll(dateCol, descCol, catCol, amtCol);

        // Filters
        TextField filterText = new TextField();
        filterText.setPromptText("Search description/category...");
        ComboBox<String> filterCategory = new ComboBox<>();
        filterCategory.getItems().addAll("All", "Food", "Transport", "Bills", "Shopping", "Health", "Education", "Other");
        filterCategory.setValue("All");
        DatePicker fromDate = new DatePicker();
        DatePicker toDate = new DatePicker();

        Label totalLabel = new Label("Total: 0.00");
        totalLabel.getStyleClass().add("total-label");

        // Data + filtering
        FilteredList<Expense> filtered = new FilteredList<>(service.getExpenses(), x -> true);
        table.setItems(filtered);

        Runnable applyFilters = () -> {
            String text = filterText.getText() == null ? "" : filterText.getText().trim().toLowerCase();
            String cat = filterCategory.getValue();
            LocalDate from = fromDate.getValue();
            LocalDate to = toDate.getValue();

            filtered.setPredicate(exp -> {
                if (exp == null) return false;

                boolean matchesText = text.isEmpty()
                        || (exp.getDescription() != null && exp.getDescription().toLowerCase().contains(text))
                        || (exp.getCategory() != null && exp.getCategory().toLowerCase().contains(text));

                boolean matchesCat = (cat == null || cat.equals("All")) || cat.equalsIgnoreCase(exp.getCategory());

                boolean matchesDate = true;
                if (from != null && exp.getDate() != null) {
                    matchesDate = !exp.getDate().isBefore(from);
                }
                if (matchesDate && to != null && exp.getDate() != null) {
                    matchesDate = !exp.getDate().isAfter(to);
                }

                return matchesText && matchesCat && matchesDate;
            });

            updateTotal(totalLabel, filtered);
        };

        filterText.textProperty().addListener((obs, o, n) -> applyFilters.run());
        filterCategory.valueProperty().addListener((obs, o, n) -> applyFilters.run());
        fromDate.valueProperty().addListener((obs, o, n) -> applyFilters.run());
        toDate.valueProperty().addListener((obs, o, n) -> applyFilters.run());

        service.getExpenses().addListener((ListChangeListener<? super Expense>) c -> applyFilters.run());
        applyFilters.run();

        // Buttons actions
        addBtn.setOnAction(e -> {
            try {
                LocalDate date = dateField.getValue();
                String desc = descField.getText();
                String cat = categoryField.getValue();
                if (cat == null || cat.isBlank()) cat = "Other";
                double amt = Double.parseDouble(amountField.getText().trim());

                if (desc == null || desc.isBlank()) {
                    showError("Description cannot be empty.");
                    return;
                }
                if (amt <= 0) {
                    showError("Amount must be greater than 0.");
                    return;
                }
                if (date == null) date = LocalDate.now();

                service.addExpense(date, desc, cat, amt);

                // Clear inputs
                descField.clear();
                amountField.clear();
                categoryField.setValue("Food");
                dateField.setValue(LocalDate.now());

            } catch (NumberFormatException ex) {
                showError("Amount must be a valid number.");
            } catch (Exception ex) {
                showError("Failed to add expense: " + ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Expense selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select an expense to update.");
                return;
            }
            try {
                LocalDate date = dateField.getValue();
                String desc = descField.getText();
                String cat = categoryField.getValue();
                if (cat == null || cat.isBlank()) cat = "Other";
                double amt = Double.parseDouble(amountField.getText().trim());

                if (desc == null || desc.isBlank()) {
                    showError("Description cannot be empty.");
                    return;
                }
                if (amt <= 0) {
                    showError("Amount must be greater than 0.");
                    return;
                }
                if (date == null) date = LocalDate.now();

                service.updateExpense(selected.getId(), date, desc, cat, amt);
                table.getSelectionModel().clearSelection();

            } catch (NumberFormatException ex) {
                showError("Amount must be a valid number.");
            } catch (Exception ex) {
                showError("Failed to update expense: " + ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Expense selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select an expense to delete.");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete selected expense?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    service.deleteExpense(selected.getId());
                }
            });
        });

        exportBtn.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Export to CSV");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            fc.setInitialFileName("expenses.csv");
            File out = fc.showSaveDialog(stage);
            if (out != null) {
                try {
                    CsvExporter.export(filtered, out);
                    Alert ok = new Alert(Alert.AlertType.INFORMATION, "Exported to: " + out.getAbsolutePath(), ButtonType.OK);
                    ok.show();
                } catch (Exception ex) {
                    showError("Failed to export: " + ex.getMessage());
                }
            }
        });

        // Table selection -> load into form
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                dateField.setValue(sel.getDate());
                descField.setText(sel.getDescription());
                categoryField.setValue(sel.getCategory());
                amountField.setText(String.valueOf(sel.getAmount()));
            }
        });

        // --- Layouts (no VBox for listing)
        GridPane form = new GridPane();
        form.setPadding(new Insets(12));
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Date"), 0, 0);
        form.add(dateField, 1, 0);
        form.add(new Label("Description"), 2, 0);
        form.add(descField, 3, 0);
        form.add(new Label("Category"), 0, 1);
        form.add(categoryField, 1, 1);
        form.add(new Label("Amount"), 2, 1);
        form.add(amountField, 3, 1);

        HBox formButtons = new HBox(8, addBtn, updateBtn, deleteBtn, exportBtn);
        formButtons.setAlignment(Pos.CENTER_LEFT);
        form.add(formButtons, 1, 2, 3, 1);

        GridPane filters = new GridPane();
        filters.setPadding(new Insets(12));
        filters.setHgap(8);
        filters.setVgap(8);
        filters.add(new Label("Search"), 0, 0);
        filters.add(filterText, 1, 0);
        filters.add(new Label("Category"), 2, 0);
        filters.add(filterCategory, 3, 0);
        filters.add(new Label("From"), 0, 1);
        filters.add(fromDate, 1, 1);
        filters.add(new Label("To"), 2, 1);
        filters.add(toDate, 3, 1);

        HBox bottomBar = new HBox();
        bottomBar.setPadding(new Insets(12));
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.getChildren().add(totalLabel);

        BorderPane root = new BorderPane();
        root.setTop(form);
        root.setCenter(table);
        root.setRight(filters);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 960, 540);
        scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private void updateTotal(Label totalLabel, Iterable<Expense> items) {
        double total = 0.0;
        for (Expense e : items) {
            total += e.getAmount();
        }
        totalLabel.setText("Total: " + money.format(total));
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
