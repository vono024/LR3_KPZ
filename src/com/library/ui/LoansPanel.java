package com.library.ui;

import com.library.dao.BookDAO;
import com.library.dao.LoanDAO;
import com.library.dao.ReaderDAO;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Reader;
import com.library.util.AlertUtil;
import com.library.util.DateUtil;
import com.library.util.DatePickerDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class LoansPanel extends JPanel {
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;
    private LoanDAO loanDAO;
    private BookDAO bookDAO;
    private ReaderDAO readerDAO;
    private JTextField searchField;

    public LoansPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.loanDAO = new LoanDAO();
        this.bookDAO = new BookDAO();
        this.readerDAO = new ReaderDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createToolbar(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadData();
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(15, 15));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel searchLabel = new JLabel("Пошук:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        searchPanel.add(searchLabel);

        searchField = new JTextField(35);
        searchField.setPreferredSize(new Dimension(350, 35));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchPanel.add(searchField);

        JButton searchBtn = new JButton("Шукати");
        searchBtn.setPreferredSize(new Dimension(120, 35));
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        searchBtn.addActionListener(e -> handleSearch());
        searchPanel.add(searchBtn);

        JLabel filterLabel = new JLabel("Фільтр:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        searchPanel.add(filterLabel);

        JComboBox<String> filterCombo = new JComboBox<>(new String[]{"Всі", "Активні", "Повернуті", "Прострочені"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        filterCombo.setPreferredSize(new Dimension(150, 35));
        filterCombo.addActionListener(e -> handleFilter((String) filterCombo.getSelectedItem()));
        searchPanel.add(filterCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addBtn = new JButton("Нова видача");
        JButton returnBtn = new JButton("Повернути книгу");
        JButton deleteBtn = new JButton("Видалити");
        JButton refreshBtn = new JButton("Оновити");

        Dimension btnSize = new Dimension(180, 40);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 16);

        addBtn.setPreferredSize(btnSize);
        addBtn.setFont(btnFont);
        addBtn.addActionListener(e -> handleAdd());

        returnBtn.setPreferredSize(btnSize);
        returnBtn.setFont(btnFont);
        returnBtn.addActionListener(e -> handleReturn());

        deleteBtn.setPreferredSize(new Dimension(150, 40));
        deleteBtn.setFont(btnFont);
        deleteBtn.addActionListener(e -> handleDelete());

        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.setFont(btnFont);
        refreshBtn.addActionListener(e -> refreshData());

        buttonPanel.add(addBtn);
        buttonPanel.add(returnBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        toolbar.add(searchPanel, BorderLayout.NORTH);
        toolbar.add(buttonPanel, BorderLayout.SOUTH);

        return toolbar;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Книга", "Читач", "Дата видачі",
                "Термін повернення", "Дата повернення", "Статус"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 17));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        return new JScrollPane(table);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Loan> loans = loanDAO.getAllLoans();

        for (Loan loan : loans) {
            Object[] row = {
                    loan.getIdLoan(),
                    loan.getBookTitle(),
                    loan.getReaderName(),
                    loan.getLoanDate(),
                    loan.getDueDate(),
                    loan.getReturnDate() != null ? loan.getReturnDate() : "",
                    translateStatus(loan.getStatus().getValue())
            };
            tableModel.addRow(row);
        }

        mainWindow.updateStatus("Завантажено видач: " + loans.size());
    }

    private String translateStatus(String status) {
        switch (status) {
            case "active": return "Активна";
            case "returned": return "Повернута";
            case "overdue": return "Прострочена";
            default: return status;
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        tableModel.setRowCount(0);
        List<Loan> loans = loanDAO.searchLoans(keyword);

        for (Loan loan : loans) {
            Object[] row = {
                    loan.getIdLoan(),
                    loan.getBookTitle(),
                    loan.getReaderName(),
                    loan.getLoanDate(),
                    loan.getDueDate(),
                    loan.getReturnDate() != null ? loan.getReturnDate() : "",
                    translateStatus(loan.getStatus().getValue())
            };
            tableModel.addRow(row);
        }
    }

    private void handleAdd() {
        List<Book> availableBooks = bookDAO.getAvailableBooks();
        if (availableBooks.isEmpty()) {
            AlertUtil.showWarning("Немає доступних книг для видачі!");
            return;
        }

        List<Reader> activeReaders = readerDAO.getActiveReaders();
        if (activeReaders.isEmpty()) {
            AlertUtil.showWarning("Немає активних читачів!");
            return;
        }

        JComboBox<Book> bookCombo = new JComboBox<>(availableBooks.toArray(new Book[0]));
        bookCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JComboBox<Reader> readerCombo = new JComboBox<>(activeReaders.toArray(new Reader[0]));
        readerCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton dueDateButton = new JButton(DateUtil.format(DateUtil.getDefaultDueDate()));
        dueDateButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        dueDateButton.setPreferredSize(new Dimension(200, 30));

        final LocalDate[] selectedDueDate = {DateUtil.getDefaultDueDate()};

        dueDateButton.addActionListener(e -> {
            LocalDate picked = DatePickerDialog.showDatePicker(this, selectedDueDate[0]);
            if (picked != null) {
                selectedDueDate[0] = picked;
                dueDateButton.setText(DateUtil.format(picked));
            }
        });

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Книга*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(bookCombo);

        JLabel l2 = new JLabel("Читач*:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(readerCombo);

        JLabel l3 = new JLabel("Термін повернення:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(dueDateButton);

        int option = JOptionPane.showConfirmDialog(this, panel, "Нова видача",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            Book selectedBook = (Book) bookCombo.getSelectedItem();
            Reader selectedReader = (Reader) readerCombo.getSelectedItem();
            LocalDate dueDate = selectedDueDate[0];

            if (selectedBook == null || selectedReader == null) {
                AlertUtil.showWarning("Оберіть книгу та читача!");
                return;
            }

            if (dueDate == null) {
                AlertUtil.showWarning("Невірний формат дати!");
                return;
            }

            Loan loan = new Loan();
            loan.setIdBook(selectedBook.getIdBook());
            loan.setIdReader(selectedReader.getIdReader());
            loan.setLoanDate(LocalDate.now());
            loan.setDueDate(dueDate);
            loan.setStatus(Loan.LoanStatus.ACTIVE);
            loan.setFineAmount(BigDecimal.ZERO);

            if (loanDAO.insertLoan(loan)) {
                AlertUtil.showInfo("Видачу створено успішно!");
                refreshData();
                mainWindow.refreshBooksPanel();
            } else {
                AlertUtil.showError("Помилка створення видачі!");
            }
        }
    }

    private void handleReturn() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть видачу!");
            return;
        }

        int loanId = (int) tableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 1);
        String status = (String) tableModel.getValueAt(selectedRow, 6);

        if (status.equals("Повернута")) {
            AlertUtil.showWarning("Книга вже повернута!");
            return;
        }

        if (AlertUtil.showConfirm("Підтвердити повернення книги \"" + bookTitle + "\"?")) {
            if (loanDAO.returnBook(loanId)) {
                AlertUtil.showInfo("Книгу повернуто успішно!");
                refreshData();
                mainWindow.refreshBooksPanel();
            } else {
                AlertUtil.showError("Помилка повернення книги!");
            }
        }
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть видачу для видалення!");
            return;
        }

        int loanId = (int) tableModel.getValueAt(selectedRow, 0);

        if (AlertUtil.showConfirm("Видалити цю видачу?")) {
            if (loanDAO.deleteLoan(loanId)) {
                AlertUtil.showInfo("Видачу видалено успішно!");
                refreshData();
                mainWindow.refreshBooksPanel();
            } else {
                AlertUtil.showError("Помилка видалення видачі!");
            }
        }
    }

    public void refreshData() {
        searchField.setText("");
        loadData();
    }

    private void handleFilter(String filterType) {
        tableModel.setRowCount(0);
        List<Loan> loans;

        switch (filterType) {
            case "Активні":
                loans = loanDAO.getActiveLoans();
                break;
            case "Прострочені":
                loans = loanDAO.getOverdueLoans();
                break;
            case "Повернуті":
                loans = loanDAO.getAllLoans();
                loans.removeIf(loan -> loan.getStatus() != Loan.LoanStatus.RETURNED);
                break;
            default:
                loans = loanDAO.getAllLoans();
        }

        for (Loan loan : loans) {
            Object[] row = {
                    loan.getIdLoan(),
                    loan.getBookTitle(),
                    loan.getReaderName(),
                    loan.getLoanDate(),
                    loan.getDueDate(),
                    loan.getReturnDate() != null ? loan.getReturnDate() : "",
                    translateStatus(loan.getStatus().getValue())
            };
            tableModel.addRow(row);
        }
    }
}