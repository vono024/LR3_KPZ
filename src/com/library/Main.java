package com.library;

import com.library.ui.MainWindow;
import com.library.util.AlertUtil;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            Font defaultFont = new Font("Segoe UI", Font.PLAIN, 16);
            UIManager.put("Label.font", defaultFont);
            UIManager.put("Button.font", defaultFont);
            UIManager.put("TextField.font", defaultFont);
            UIManager.put("TextArea.font", defaultFont);
            UIManager.put("Table.font", defaultFont);
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 16));
            UIManager.put("Menu.font", defaultFont);
            UIManager.put("MenuItem.font", defaultFont);
            UIManager.put("ComboBox.font", defaultFont);
            UIManager.put("CheckBox.font", defaultFont);
            UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.BOLD, 16));

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!DatabaseConnection.getInstance().testConnection()) {
            AlertUtil.showError("Не вдалося підключитися до бази даних!\nПеревірте налаштування у DatabaseConnection.java");
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            MainWindow mainWindow = new MainWindow();
            mainWindow.setVisible(true);
        });
    }
}