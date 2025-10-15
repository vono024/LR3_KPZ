package com.library.ui;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JTabbedPane tabbedPane;
    private JLabel statusLabel;

    private BooksPanel booksPanel;
    private ReadersPanel readersPanel;
    private LoansPanel loansPanel;
    private AuthorsPanel authorsPanel;
    private ReportsPanel reportsPanel;

    public MainWindow() {
        setTitle("Система управління бібліотекою");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLayout(new BorderLayout());

        add(createMenuBar(), BorderLayout.NORTH);
        add(createStatusBar(), BorderLayout.SOUTH);
        add(createTabbedPane(), BorderLayout.CENTER);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Вихід");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu dataMenu = new JMenu("Дані");
        JMenuItem refreshItem = new JMenuItem("Оновити всі дані");
        refreshItem.addActionListener(e -> refreshAllData());
        dataMenu.add(refreshItem);

        JMenu helpMenu = new JMenu("Довідка");
        JMenuItem aboutItem = new JMenuItem("Про програму");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(dataMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusLabel = new JLabel("Готово до роботи");
        statusBar.add(statusLabel);
        return statusBar;
    }

    private JTabbedPane createTabbedPane() {
        tabbedPane = new JTabbedPane();

        booksPanel = new BooksPanel(this);
        tabbedPane.addTab("Книги", booksPanel);

        readersPanel = new ReadersPanel(this);
        tabbedPane.addTab("Читачі", readersPanel);

        loansPanel = new LoansPanel(this);
        tabbedPane.addTab("Видачі", loansPanel);

        authorsPanel = new AuthorsPanel(this);
        tabbedPane.addTab("Автори", authorsPanel);

        reportsPanel = new ReportsPanel(this);
        tabbedPane.addTab("Звіти", reportsPanel);

        return tabbedPane;
    }

    public void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    private void refreshAllData() {
        if (booksPanel != null) booksPanel.refreshData();
        if (readersPanel != null) readersPanel.refreshData();
        if (loansPanel != null) loansPanel.refreshData();
        if (authorsPanel != null) authorsPanel.refreshData();
        if (reportsPanel != null) reportsPanel.refreshData();
        updateStatus("Дані оновлено");
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Система управління бібліотекою\nВерсія: 1.0\n\nТехнології: Java Swing, MySQL",
                "Про програму",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshLoansPanel() {
        if (loansPanel != null) {
            loansPanel.refreshData();
        }
    }

    public void refreshBooksPanel() {
        if (booksPanel != null) {
            booksPanel.refreshData();
        }
    }
}