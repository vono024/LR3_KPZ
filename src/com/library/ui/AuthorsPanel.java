package com.library.ui;

import com.library.dao.AuthorDAO;
import com.library.model.Author;
import com.library.util.AlertUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AuthorsPanel extends JPanel {
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;
    private AuthorDAO authorDAO;
    private JTextField searchField;

    public AuthorsPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.authorDAO = new AuthorDAO();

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
        String[] columns = {"ID", "Повне ім'я", "Рік народження", "Країна", "Біографія"};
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
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(500);

        return new JScrollPane(table);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Author> authors = authorDAO.getAllAuthors();

        for (Author author : authors) {
            Object[] row = {
                    author.getIdAuthor(),
                    author.getFullName(),
                    author.getBirthYear() != null ? author.getBirthYear() : "",
                    author.getCountry(),
                    author.getBiography()
            };
            tableModel.addRow(row);
        }

        mainWindow.updateStatus("Завантажено авторів: " + authors.size());
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        tableModel.setRowCount(0);
        List<Author> authors = authorDAO.searchAuthors(keyword);

        for (Author author : authors) {
            Object[] row = {
                    author.getIdAuthor(),
                    author.getFullName(),
                    author.getBirthYear() != null ? author.getBirthYear() : "",
                    author.getCountry(),
                    author.getBiography()
            };
            tableModel.addRow(row);
        }
    }

    private void handleAdd() {
        JTextField nameField = new JTextField(30);
        JTextField yearField = new JTextField(30);
        JTextField countryField = new JTextField(30);
        JTextArea bioArea = new JTextArea(5, 30);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        JScrollPane bioScroll = new JScrollPane(bioArea);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        nameField.setFont(fieldFont);
        yearField.setFont(fieldFont);
        countryField.setFont(fieldFont);
        bioArea.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Повне ім'я*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(nameField);

        JLabel l2 = new JLabel("Рік народження:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(yearField);

        JLabel l3 = new JLabel("Країна:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(countryField);

        JLabel l4 = new JLabel("Біографія:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(bioScroll);

        int option = JOptionPane.showConfirmDialog(this, panel, "Додати автора",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть ім'я автора!");
                return;
            }

            try {
                Author author = new Author();
                author.setFullName(nameField.getText().trim());

                if (!yearField.getText().trim().isEmpty()) {
                    author.setBirthYear(Integer.parseInt(yearField.getText().trim()));
                }

                author.setCountry(countryField.getText().trim());
                author.setBiography(bioArea.getText().trim());

                if (authorDAO.insertAuthor(author)) {
                    AlertUtil.showInfo("Автора додано успішно!");
                    refreshData();
                } else {
                    AlertUtil.showError("Помилка додавання автора!");
                }
            } catch (NumberFormatException e) {
                AlertUtil.showWarning("Невірний формат року!");
            }
        }
    }

    private void handleEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть автора для редагування!");
            return;
        }

        int authorId = (int) tableModel.getValueAt(selectedRow, 0);
        Author author = authorDAO.getAuthorById(authorId);

        if (author == null) {
            AlertUtil.showError("Автора не знайдено!");
            return;
        }

        JTextField nameField = new JTextField(author.getFullName(), 30);
        JTextField yearField = new JTextField(author.getBirthYear() != null ?
                author.getBirthYear().toString() : "", 30);
        JTextField countryField = new JTextField(author.getCountry(), 30);
        JTextArea bioArea = new JTextArea(author.getBiography(), 5, 30);
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        JScrollPane bioScroll = new JScrollPane(bioArea);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        nameField.setFont(fieldFont);
        yearField.setFont(fieldFont);
        countryField.setFont(fieldFont);
        bioArea.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Повне ім'я*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(nameField);

        JLabel l2 = new JLabel("Рік народження:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(yearField);

        JLabel l3 = new JLabel("Країна:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(countryField);

        JLabel l4 = new JLabel("Біографія:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(bioScroll);

        int option = JOptionPane.showConfirmDialog(this, panel, "Редагувати автора",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть ім'я автора!");
                return;
            }

            try {
                author.setFullName(nameField.getText().trim());

                if (!yearField.getText().trim().isEmpty()) {
                    author.setBirthYear(Integer.parseInt(yearField.getText().trim()));
                } else {
                    author.setBirthYear(null);
                }

                author.setCountry(countryField.getText().trim());
                author.setBiography(bioArea.getText().trim());

                if (authorDAO.updateAuthor(author)) {
                    AlertUtil.showInfo("Дані автора оновлено успішно!");
                    refreshData();
                } else {
                    AlertUtil.showError("Помилка оновлення даних автора!");
                }
            } catch (NumberFormatException e) {
                AlertUtil.showWarning("Невірний формат року!");
            }
        }
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть автора для видалення!");
            return;
        }

        int authorId = (int) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        if (AlertUtil.showConfirm("Видалити автора \"" + name + "\"?")) {
            if (authorDAO.deleteAuthor(authorId)) {
                AlertUtil.showInfo("Автора видалено успішно!");
                refreshData();
            } else {
                AlertUtil.showError("Помилка видалення автора!");
            }
        }
    }

    public void refreshData() {
        searchField.setText("");
        loadData();
    }
}