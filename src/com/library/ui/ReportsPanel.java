package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.LoanDAO;
import com.library.dao.ReaderDAO;
import com.library.model.Loan;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReportsPanel extends JPanel {
    private MainWindow mainWindow;
    private BookDAO bookDAO;
    private ReaderDAO readerDAO;
    private LoanDAO loanDAO;

    private JLabel totalBooksLabel;
    private JLabel availableBooksLabel;
    private JLabel totalReadersLabel;
    private JLabel activeLoansLabel;
    private JLabel overdueLoansLabel;
    private JTextArea overdueTextArea;

    public ReportsPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.bookDAO = new BookDAO();
        this.readerDAO = new ReaderDAO();
        this.loanDAO = new LoanDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        mainPanel.add(createTitleLabel());
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(createStatisticsPanel());
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(createOverduePanel());
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(createButtonPanel());

        add(new JScrollPane(mainPanel), BorderLayout.CENTER);

        loadData();
    }

    private JLabel createTitleLabel() {
        JLabel titleLabel = new JLabel("Звіти та статистика");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return titleLabel;
    }

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 20, 20));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Загальна статистика",
                0,
                0,
                new Font("Segoe UI", Font.BOLD, 20)
        ));
        panel.setMaximumSize(new Dimension(1400, 250));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalBooksLabel = new JLabel("0");
        availableBooksLabel = new JLabel("0");
        totalReadersLabel = new JLabel("0");
        activeLoansLabel = new JLabel("0");
        overdueLoansLabel = new JLabel("0");

        Font labelFont = new Font("Segoe UI", Font.BOLD, 32);
        totalBooksLabel.setFont(labelFont);
        availableBooksLabel.setFont(labelFont);
        totalReadersLabel.setFont(labelFont);
        activeLoansLabel.setFont(labelFont);
        overdueLoansLabel.setFont(labelFont);

        panel.add(createStatBox("Всього книг:", totalBooksLabel));
        panel.add(createStatBox("Доступно книг:", availableBooksLabel));
        panel.add(createStatBox("Всього читачів:", totalReadersLabel));
        panel.add(createStatBox("Активні видачі:", activeLoansLabel));
        panel.add(createStatBox("Прострочені видачі:", overdueLoansLabel));

        return panel;
    }

    private JPanel createStatBox(String title, JLabel valueLabel) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        box.setBackground(new Color(236, 240, 241));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setForeground(new Color(52, 73, 94));

        box.add(Box.createVerticalStrut(10));
        box.add(titleLabel);
        box.add(Box.createVerticalStrut(10));
        box.add(valueLabel);
        box.add(Box.createVerticalStrut(10));

        return box;
    }

    private JPanel createOverduePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Прострочені видачі",
                0,
                0,
                new Font("Segoe UI", Font.BOLD, 20)
        ));
        panel.setMaximumSize(new Dimension(1400, 400));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        overdueTextArea = new JTextArea(12, 80);
        overdueTextArea.setEditable(false);
        overdueTextArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        overdueTextArea.setLineWrap(false);

        JScrollPane scrollPane = new JScrollPane(overdueTextArea);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setMaximumSize(new Dimension(1400, 70));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton refreshBtn = new JButton("Оновити дані");
        refreshBtn.setPreferredSize(new Dimension(180, 45));
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        refreshBtn.addActionListener(e -> refreshData());

        panel.add(refreshBtn);

        return panel;
    }

    private void loadData() {
        int totalBooks = bookDAO.getAllBooks().size();
        int availableBooks = bookDAO.getAvailableBooks().size();
        int totalReaders = readerDAO.getAllReaders().size();
        int activeLoans = loanDAO.getActiveLoans().size();
        List<Loan> overdueLoans = loanDAO.getOverdueLoans();

        totalBooksLabel.setText(String.valueOf(totalBooks));
        availableBooksLabel.setText(String.valueOf(availableBooks));
        totalReadersLabel.setText(String.valueOf(totalReaders));
        activeLoansLabel.setText(String.valueOf(activeLoans));
        overdueLoansLabel.setText(String.valueOf(overdueLoans.size()));

        StringBuilder overdueText = new StringBuilder();
        if (overdueLoans.isEmpty()) {
            overdueText.append("Немає прострочених видач");
        } else {
            overdueText.append(String.format("%-50s | %-35s | %-15s\n",
                    "КНИГА", "ЧИТАЧ", "ТЕРМІН ПОВЕРНЕННЯ"));
            overdueText.append("-".repeat(105)).append("\n");

            for (Loan loan : overdueLoans) {
                String bookTitle = loan.getBookTitle();
                if (bookTitle.length() > 48) {
                    bookTitle = bookTitle.substring(0, 45) + "...";
                }

                String readerName = loan.getReaderName();
                if (readerName.length() > 33) {
                    readerName = readerName.substring(0, 30) + "...";
                }

                overdueText.append(String.format("%-50s | %-35s | %s\n",
                        bookTitle,
                        readerName,
                        loan.getDueDate()));
            }
        }
        overdueTextArea.setText(overdueText.toString());
        overdueTextArea.setCaretPosition(0);

        mainWindow.updateStatus("Звіт оновлено");
    }

    public void refreshData() {
        loadData();
    }
}