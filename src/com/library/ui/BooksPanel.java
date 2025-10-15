package com.library.ui;

import com.library.dao.BookDAO;
import com.library.model.Book;
import com.library.util.AlertUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BooksPanel extends JPanel {
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;
    private BookDAO bookDAO;
    private JTextField searchField;

    public BooksPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.bookDAO = new BookDAO();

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

        JLabel sortLabel = new JLabel("Сортувати:");
        sortLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        searchPanel.add(sortLabel);

        JComboBox<String> sortCombo = new JComboBox<>(new String[]{"За назвою", "За автором", "За роком"});
        sortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sortCombo.setPreferredSize(new Dimension(150, 35));
        sortCombo.addActionListener(e -> handleSort((String) sortCombo.getSelectedItem()));
        searchPanel.add(sortCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton addBtn = new JButton("Додати");
        JButton editBtn = new JButton("Редагувати");
        JButton deleteBtn = new JButton("Видалити");
        JButton refreshBtn = new JButton("Оновити");

        Dimension btnSize = new Dimension(150, 40);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 16);

        addBtn.setPreferredSize(btnSize);
        addBtn.setFont(btnFont);
        addBtn.addActionListener(e -> handleAdd());

        editBtn.setPreferredSize(btnSize);
        editBtn.setFont(btnFont);
        editBtn.addActionListener(e -> handleEdit());

        deleteBtn.setPreferredSize(btnSize);
        deleteBtn.setFont(btnFont);
        deleteBtn.addActionListener(e -> handleDelete());

        refreshBtn.setPreferredSize(btnSize);
        refreshBtn.setFont(btnFont);
        refreshBtn.addActionListener(e -> refreshData());

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        toolbar.add(searchPanel, BorderLayout.NORTH);
        toolbar.add(buttonPanel, BorderLayout.SOUTH);

        return toolbar;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Назва", "Автор", "ISBN", "Видавництво",
                "Рік", "Жанр", "Всього", "Доступно"};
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
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);

        return new JScrollPane(table);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Book> books = bookDAO.getAllBooks();

        for (Book book : books) {
            Object[] row = {
                    book.getIdBook(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getPublisher(),
                    book.getYearPublished(),
                    book.getGenre(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
            };
            tableModel.addRow(row);
        }

        mainWindow.updateStatus("Завантажено книг: " + books.size());
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        tableModel.setRowCount(0);
        List<Book> books = bookDAO.searchBooks(keyword);

        for (Book book : books) {
            Object[] row = {
                    book.getIdBook(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getPublisher(),
                    book.getYearPublished(),
                    book.getGenre(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
            };
            tableModel.addRow(row);
        }
    }

    private void handleAdd() {
        JTextField titleField = new JTextField(30);
        JTextField authorField = new JTextField(30);
        JTextField isbnField = new JTextField(30);
        JTextField publisherField = new JTextField(30);
        JTextField yearField = new JTextField(30);
        JTextField genreField = new JTextField(30);
        JTextField totalCopiesField = new JTextField("1", 30);
        JTextField availableCopiesField = new JTextField("1", 30);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        titleField.setFont(fieldFont);
        authorField.setFont(fieldFont);
        isbnField.setFont(fieldFont);
        publisherField.setFont(fieldFont);
        yearField.setFont(fieldFont);
        genreField.setFont(fieldFont);
        totalCopiesField.setFont(fieldFont);
        availableCopiesField.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Назва*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(titleField);

        JLabel l2 = new JLabel("Автор*:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(authorField);

        JLabel l3 = new JLabel("ISBN:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(isbnField);

        JLabel l4 = new JLabel("Видавництво:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(publisherField);

        JLabel l5 = new JLabel("Рік видання:");
        l5.setFont(labelFont);
        panel.add(l5);
        panel.add(yearField);

        JLabel l6 = new JLabel("Жанр:");
        l6.setFont(labelFont);
        panel.add(l6);
        panel.add(genreField);

        JLabel l7 = new JLabel("Всього примірників*:");
        l7.setFont(labelFont);
        panel.add(l7);
        panel.add(totalCopiesField);

        JLabel l8 = new JLabel("Доступно примірників*:");
        l8.setFont(labelFont);
        panel.add(l8);
        panel.add(availableCopiesField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Додати книгу",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть обов'язкові поля!");
                return;
            }

            try {
                Book book = new Book();
                book.setTitle(titleField.getText().trim());
                book.setAuthor(authorField.getText().trim());
                book.setIsbn(isbnField.getText().trim());
                book.setPublisher(publisherField.getText().trim());

                if (!yearField.getText().trim().isEmpty()) {
                    book.setYearPublished(Integer.parseInt(yearField.getText().trim()));
                }

                book.setGenre(genreField.getText().trim());
                book.setTotalCopies(Integer.parseInt(totalCopiesField.getText().trim()));
                book.setAvailableCopies(Integer.parseInt(availableCopiesField.getText().trim()));

                if (bookDAO.insertBook(book)) {
                    AlertUtil.showInfo("Книгу додано успішно!");
                    refreshData();
                } else {
                    AlertUtil.showError("Помилка додавання книги!");
                }
            } catch (NumberFormatException e) {
                AlertUtil.showWarning("Невірний формат числа!");
            }
        }
    }

    private void handleEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть книгу для редагування!");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        Book book = bookDAO.getBookById(bookId);

        if (book == null) {
            AlertUtil.showError("Книгу не знайдено!");
            return;
        }

        JTextField titleField = new JTextField(book.getTitle(), 30);
        JTextField authorField = new JTextField(book.getAuthor(), 30);
        JTextField isbnField = new JTextField(book.getIsbn(), 30);
        JTextField publisherField = new JTextField(book.getPublisher(), 30);
        JTextField yearField = new JTextField(book.getYearPublished() != null ?
                book.getYearPublished().toString() : "", 30);
        JTextField genreField = new JTextField(book.getGenre(), 30);
        JTextField totalCopiesField = new JTextField(String.valueOf(book.getTotalCopies()), 30);
        JTextField availableCopiesField = new JTextField(String.valueOf(book.getAvailableCopies()), 30);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        titleField.setFont(fieldFont);
        authorField.setFont(fieldFont);
        isbnField.setFont(fieldFont);
        publisherField.setFont(fieldFont);
        yearField.setFont(fieldFont);
        genreField.setFont(fieldFont);
        totalCopiesField.setFont(fieldFont);
        availableCopiesField.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Назва*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(titleField);

        JLabel l2 = new JLabel("Автор*:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(authorField);

        JLabel l3 = new JLabel("ISBN:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(isbnField);

        JLabel l4 = new JLabel("Видавництво:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(publisherField);

        JLabel l5 = new JLabel("Рік видання:");
        l5.setFont(labelFont);
        panel.add(l5);
        panel.add(yearField);

        JLabel l6 = new JLabel("Жанр:");
        l6.setFont(labelFont);
        panel.add(l6);
        panel.add(genreField);

        JLabel l7 = new JLabel("Всього примірників*:");
        l7.setFont(labelFont);
        panel.add(l7);
        panel.add(totalCopiesField);

        JLabel l8 = new JLabel("Доступно примірників*:");
        l8.setFont(labelFont);
        panel.add(l8);
        panel.add(availableCopiesField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Редагувати книгу",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть обов'язкові поля!");
                return;
            }

            try {
                book.setTitle(titleField.getText().trim());
                book.setAuthor(authorField.getText().trim());
                book.setIsbn(isbnField.getText().trim());
                book.setPublisher(publisherField.getText().trim());

                if (!yearField.getText().trim().isEmpty()) {
                    book.setYearPublished(Integer.parseInt(yearField.getText().trim()));
                }

                book.setGenre(genreField.getText().trim());
                book.setTotalCopies(Integer.parseInt(totalCopiesField.getText().trim()));
                book.setAvailableCopies(Integer.parseInt(availableCopiesField.getText().trim()));

                if (bookDAO.updateBook(book)) {
                    AlertUtil.showInfo("Книгу оновлено успішно!");
                    refreshData();
                } else {
                    AlertUtil.showError("Помилка оновлення книги!");
                }
            } catch (NumberFormatException e) {
                AlertUtil.showWarning("Невірний формат числа!");
            }
        }
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть книгу для видалення!");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);

        if (AlertUtil.showConfirm("Видалити книгу \"" + title + "\"?")) {
            if (bookDAO.deleteBook(bookId)) {
                AlertUtil.showInfo("Книгу видалено успішно!");
                refreshData();
            } else {
                AlertUtil.showError("Помилка видалення книги!");
            }
        }
    }

    public void refreshData() {
        searchField.setText("");
        loadData();
    }

    private void handleSort(String sortType) {
        List<Book> books = bookDAO.getAllBooks();

        switch (sortType) {
            case "За назвою":
                books.sort((b1, b2) -> b1.getTitle().compareToIgnoreCase(b2.getTitle()));
                break;
            case "За автором":
                books.sort((b1, b2) -> b1.getAuthor().compareToIgnoreCase(b2.getAuthor()));
                break;
            case "За роком":
                books.sort((b1, b2) -> {
                    Integer y1 = b1.getYearPublished();
                    Integer y2 = b2.getYearPublished();
                    if (y1 == null) return 1;
                    if (y2 == null) return -1;
                    return y2.compareTo(y1);
                });
                break;
        }

        tableModel.setRowCount(0);
        for (Book book : books) {
            Object[] row = {
                    book.getIdBook(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getPublisher(),
                    book.getYearPublished(),
                    book.getGenre(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
            };
            tableModel.addRow(row);
        }
    }
}