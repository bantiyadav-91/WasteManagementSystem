package com.wastemanagement.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.DecimalFormat;

/** Shared colours, fonts and button styles for the desktop screens. */
public final class UiTheme {

    public static final Color PRIMARY = new Color(0x1B5E20);
    public static final Color PRIMARY_DARK = new Color(0x0D3B12);
    public static final Color SECONDARY = new Color(0xE8F5E9);
    public static final Color BACKGROUND = new Color(0xF4F6F4);
    public static final Color ACCENT = new Color(0x1565C0);
    public static final Color HIGHLIGHT = new Color(0xEF6C00);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x52606D);
    public static final Color DANGER = new Color(0xC62828);
    public static final Color LINE = new Color(0xD5DDD5);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font NUMBER = new Font("Segoe UI", Font.BOLD, 26);

    private static final DecimalFormat KG = new DecimalFormat("#,##0.00");
    private static final DecimalFormat COUNT = new DecimalFormat("#,##0");

    private UiTheme() {
    }

    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", BODY);
        UIManager.put("Component.arc", Integer.valueOf(8));
        UIManager.put("Button.arc", Integer.valueOf(8));
        UIManager.put("TextComponent.arc", Integer.valueOf(6));
        UIManager.put("Table.selectionBackground", new Color(0xC8E6C9));
        UIManager.put("Table.selectionForeground", PRIMARY_DARK);
        UIManager.put("Table.alternateRowColor", new Color(0xF7FBF7));
        UIManager.put("Component.focusColor", ACCENT);
    }

    public static String kilograms(BigDecimal value) {
        return KG.format(value == null ? BigDecimal.ZERO : value);
    }

    public static String count(int value) {
        return COUNT.format(value);
    }

    public static JButton button(String text, String style) {
        JButton button = new JButton(text);
        button.setFont(BODY);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty("FlatLaf.style", style);
        return button;
    }

    public static JButton primaryButton(String text) {
        return button(text, "background: #1B5E20; foreground: #FFFFFF");
    }

    public static JButton accentButton(String text) {
        return button(text, "background: #1565C0; foreground: #FFFFFF");
    }

    public static JButton neutralButton(String text) {
        return button(text, "background: #E8F5E9; foreground: #1B5E20");
    }

    public static JButton dangerButton(String text) {
        return button(text, "background: #C62828; foreground: #FFFFFF");
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static void page(JComponent component) {
        component.setBackground(BACKGROUND);
        component.setOpaque(true);
    }
}
