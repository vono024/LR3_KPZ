package com.library.util;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class DatePickerDialog {

    public static LocalDate showDatePicker(Component parent, LocalDate initialDate) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Оберіть дату", true);
        dialog.setLayout(new BorderLayout(10, 10));

        LocalDate current = initialDate != null ? initialDate : LocalDate.now();

        JPanel topPanel = new JPanel(new FlowLayout());
        JComboBox<Integer> monthCombo = new JComboBox<>();
        for (int i = 1; i <= 12; i++) {
            monthCombo.addItem(i);
        }
        monthCombo.setSelectedItem(current.getMonthValue());

        JComboBox<Integer> yearCombo = new JComboBox<>();
        for (int i = current.getYear() - 5; i <= current.getYear() + 5; i++) {
            yearCombo.addItem(i);
        }
        yearCombo.setSelectedItem(current.getYear());

        topPanel.add(new JLabel("Місяць:"));
        topPanel.add(monthCombo);
        topPanel.add(new JLabel("Рік:"));
        topPanel.add(yearCombo);

        JPanel calendarPanel = new JPanel(new GridLayout(7, 7, 5, 5));
        final LocalDate[] selectedDate = {current};

        Runnable updateCalendar = () -> {
            calendarPanel.removeAll();
            int month = (Integer) monthCombo.getSelectedItem();
            int year = (Integer) yearCombo.getSelectedItem();

            String[] days = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд"};
            for (String day : days) {
                JLabel label = new JLabel(day, SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                calendarPanel.add(label);
            }

            YearMonth yearMonth = YearMonth.of(year, month);
            LocalDate firstDay = yearMonth.atDay(1);
            int dayOfWeek = firstDay.getDayOfWeek().getValue();

            for (int i = 1; i < dayOfWeek; i++) {
                calendarPanel.add(new JLabel(""));
            }

            for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
                final int d = day;
                JButton dayButton = new JButton(String.valueOf(day));
                dayButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                LocalDate date = LocalDate.of(year, month, day);
                if (date.equals(selectedDate[0])) {
                    dayButton.setBackground(new Color(52, 152, 219));
                    dayButton.setForeground(Color.WHITE);
                }

                dayButton.addActionListener(e -> {
                    selectedDate[0] = LocalDate.of(year, month, d);
                    dialog.dispose();
                });

                calendarPanel.add(dayButton);
            }

            calendarPanel.revalidate();
            calendarPanel.repaint();
        };

        monthCombo.addActionListener(e -> updateCalendar.run());
        yearCombo.addActionListener(e -> updateCalendar.run());

        updateCalendar.run();

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton todayBtn = new JButton("Сьогодні");
        todayBtn.addActionListener(e -> {
            selectedDate[0] = LocalDate.now();
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("Скасувати");
        cancelBtn.addActionListener(e -> {
            selectedDate[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(todayBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(calendarPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return selectedDate[0];
    }
}