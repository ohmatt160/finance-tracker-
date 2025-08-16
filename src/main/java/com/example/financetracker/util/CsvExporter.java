package com.example.financetracker.util;

import com.example.financetracker.model.Expense;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;

public class CsvExporter {
    public static void export(Iterable<Expense> items, File file) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write("id,date,description,category,amount\n");
            for (Expense e : items) {
                fw.write(e.getId() + "," +
                        e.getDate() + "," +
                        escape(e.getDescription()) + "," +
                        escape(e.getCategory()) + "," +
                        e.getAmount() + "\n");
            }
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\\\"").replace("\n", " ");

        if (out.contains(",") || out.contains("\"")) {
            out = "\"" + out.replace("\"", "\"\"") + "\"";

        }
        return out;
    }
}
