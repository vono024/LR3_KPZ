package com.library.ui;

import com.library.dao.ReaderDAO;
import com.library.model.Reader;
import com.library.util.AlertUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReadersPanel extends JPanel {
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;
    private ReaderDAO readerDAO;
    private JTextField searchField;

    public ReadersPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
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

        JLabel sortLabel = new JLabel("Сортувати:");
        sortLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        searchPanel.add(sortLabel);

        JComboBox<String> sortCombo = new JComboBox<>(new String[]{"За прізвищем", "За датою реєстрації"});
        sortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sortCombo.setPreferredSize(new Dimension(180, 35));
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
        String[] columns = {"ID", "Прізвище", "Ім'я", "По батькові",
                "Телефон", "Email", "Адреса", "Активний"};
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
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setPreferredWidth(250);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);

        return new JScrollPane(table);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Reader> readers = readerDAO.getAllReaders();

        for (Reader reader : readers) {
            Object[] row = {
                    reader.getIdReader(),
                    reader.getLastName(),
                    reader.getFirstName(),
                    reader.getMiddleName(),
                    reader.getPhone(),
                    reader.getEmail(),
                    reader.getAddress(),
                    reader.isActive() ? "Так" : "Ні"
            };
            tableModel.addRow(row);
        }

        mainWindow.updateStatus("Завантажено читачів: " + readers.size());
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        tableModel.setRowCount(0);
        List<Reader> readers = readerDAO.searchReaders(keyword);

        for (Reader reader : readers) {
            Object[] row = {
                    reader.getIdReader(),
                    reader.getLastName(),
                    reader.getFirstName(),
                    reader.getMiddleName(),
                    reader.getPhone(),
                    reader.getEmail(),
                    reader.getAddress(),
                    reader.isActive() ? "Так" : "Ні"
            };
            tableModel.addRow(row);
        }
    }

    private void handleAdd() {
        JTextField lastNameField = new JTextField(30);
        JTextField firstNameField = new JTextField(30);
        JTextField middleNameField = new JTextField(30);
        JTextField phoneField = new JTextField(30);
        JTextField emailField = new JTextField(30);
        JTextField addressField = new JTextField(30);
        JCheckBox activeCheck = new JCheckBox("", true);

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        lastNameField.setFont(fieldFont);
        firstNameField.setFont(fieldFont);
        middleNameField.setFont(fieldFont);
        phoneField.setFont(fieldFont);
        emailField.setFont(fieldFont);
        addressField.setFont(fieldFont);
        activeCheck.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Прізвище*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(lastNameField);

        JLabel l2 = new JLabel("Ім'я*:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(firstNameField);

        JLabel l3 = new JLabel("По батькові:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(middleNameField);

        JLabel l4 = new JLabel("Телефон:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(phoneField);

        JLabel l5 = new JLabel("Email:");
        l5.setFont(labelFont);
        panel.add(l5);
        panel.add(emailField);

        JLabel l6 = new JLabel("Адреса:");
        l6.setFont(labelFont);
        panel.add(l6);
        panel.add(addressField);

        JLabel l7 = new JLabel("Активний:");
        l7.setFont(labelFont);
        panel.add(l7);
        panel.add(activeCheck);

        int option = JOptionPane.showConfirmDialog(this, panel, "Додати читача",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (lastNameField.getText().trim().isEmpty() || firstNameField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть обов'язкові поля!");
                return;
            }

            Reader reader = new Reader();
            reader.setLastName(lastNameField.getText().trim());
            reader.setFirstName(firstNameField.getText().trim());
            reader.setMiddleName(middleNameField.getText().trim());
            reader.setPhone(phoneField.getText().trim());
            reader.setEmail(emailField.getText().trim());
            reader.setAddress(addressField.getText().trim());
            reader.setRegistrationDate(LocalDate.now());
            reader.setActive(activeCheck.isSelected());

            if (readerDAO.insertReader(reader)) {
                AlertUtil.showInfo("Читача додано успішно!");
                refreshData();
            } else {
                AlertUtil.showError("Помилка додавання читача!");
            }
        }
    }

    private void handleEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть читача для редагування!");
            return;
        }

        int readerId = (int) tableModel.getValueAt(selectedRow, 0);
        Reader reader = readerDAO.getReaderById(readerId);

        if (reader == null) {
            AlertUtil.showError("Читача не знайдено!");
            return;
        }

        JTextField lastNameField = new JTextField(reader.getLastName(), 30);
        JTextField firstNameField = new JTextField(reader.getFirstName(), 30);
        JTextField middleNameField = new JTextField(reader.getMiddleName(), 30);
        JTextField phoneField = new JTextField(reader.getPhone(), 30);
        JTextField emailField = new JTextField(reader.getEmail(), 30);
        JTextField addressField = new JTextField(reader.getAddress(), 30);
        JCheckBox activeCheck = new JCheckBox("", reader.isActive());

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        lastNameField.setFont(fieldFont);
        firstNameField.setFont(fieldFont);
        middleNameField.setFont(fieldFont);
        phoneField.setFont(fieldFont);
        emailField.setFont(fieldFont);
        addressField.setFont(fieldFont);
        activeCheck.setFont(fieldFont);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel l1 = new JLabel("Прізвище*:");
        l1.setFont(labelFont);
        panel.add(l1);
        panel.add(lastNameField);

        JLabel l2 = new JLabel("Ім'я*:");
        l2.setFont(labelFont);
        panel.add(l2);
        panel.add(firstNameField);

        JLabel l3 = new JLabel("По батькові:");
        l3.setFont(labelFont);
        panel.add(l3);
        panel.add(middleNameField);

        JLabel l4 = new JLabel("Телефон:");
        l4.setFont(labelFont);
        panel.add(l4);
        panel.add(phoneField);

        JLabel l5 = new JLabel("Email:");
        l5.setFont(labelFont);
        panel.add(l5);
        panel.add(emailField);

        JLabel l6 = new JLabel("Адреса:");
        l6.setFont(labelFont);
        panel.add(l6);
        panel.add(addressField);

        JLabel l7 = new JLabel("Активний:");
        l7.setFont(labelFont);
        panel.add(l7);
        panel.add(activeCheck);

        int option = JOptionPane.showConfirmDialog(this, panel, "Редагувати читача",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            if (lastNameField.getText().trim().isEmpty() || firstNameField.getText().trim().isEmpty()) {
                AlertUtil.showWarning("Заповніть обов'язкові поля!");
                return;
            }

            reader.setLastName(lastNameField.getText().trim());
            reader.setFirstName(firstNameField.getText().trim());
            reader.setMiddleName(middleNameField.getText().trim());
            reader.setPhone(phoneField.getText().trim());
            reader.setEmail(emailField.getText().trim());
            reader.setAddress(addressField.getText().trim());
            reader.setActive(activeCheck.isSelected());

            if (readerDAO.updateReader(reader)) {
                AlertUtil.showInfo("Дані читача оновлено успішно!");
                refreshData();
            } else {
                AlertUtil.showError("Помилка оновлення даних читача!");
            }
        }
    }

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.showWarning("Виберіть читача для видалення!");
            return;
        }

        int readerId = (int) tableModel.getValueAt(selectedRow, 0);
        String name = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);

        if (AlertUtil.showConfirm("Видалити читача \"" + name + "\"?")) {
            if (readerDAO.deleteReader(readerId)) {
                AlertUtil.showInfo("Читача видалено успішно!");
                refreshData();
            } else {
                AlertUtil.showError("Помилка видалення читача!");
            }
        }
    }

    public void refreshData() {
        searchField.setText("");
        loadData();
    }

    private void handleSort(String sortType) {
        List<Reader> readers = readerDAO.getAllReaders();

        switch (sortType) {
            case "За прізвищем":
                readers.sort((r1, r2) -> r1.getLastName().compareToIgnoreCase(r2.getLastName()));
                break;
            case "За датою реєстрації":
                readers.sort((r1, r2) -> {
                    if (r1.getRegistrationDate() == null) return 1;
                    if (r2.getRegistrationDate() == null) return -1;
                    return r2.getRegistrationDate().compareTo(r1.getRegistrationDate());
                });
                break;
        }

        tableModel.setRowCount(0);
        for (Reader reader : readers) {
            Object[] row = {
                    reader.getIdReader(),
                    reader.getLastName(),
                    reader.getFirstName(),
                    reader.getMiddleName(),
                    reader.getPhone(),
                    reader.getEmail(),
                    reader.getAddress(),
                    reader.isActive() ? "Так" : "Ні"
            };
            tableModel.addRow(row);
        }
    }
}