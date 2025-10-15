package com.library.util;

import javax.swing.*;

public class AlertUtil {

    public static void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "Інформація", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Помилка", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(String message) {
        JOptionPane.showMessageDialog(null, message, "Увага", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean showConfirm(String message) {
        int result = JOptionPane.showConfirmDialog(null, message, "Підтвердження",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}