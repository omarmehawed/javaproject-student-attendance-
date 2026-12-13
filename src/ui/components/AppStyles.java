package ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Shared typography and Swing component styling helpers for Attendly.
 */
public class AppStyles {
    public static final String FONT_FAMILY = resolveFontFamily();

    public static final Font PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font HELPER = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font SMALL_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font STAT_VALUE = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);

    private static String resolveFontFamily() {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (int i = 0; i < available.length; i++) {
            if ("Segoe UI".equalsIgnoreCase(available[i])) {
                return available[i];
            }
        }
        return Font.SANS_SERIF;
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON);
        btn.setBackground(AppColors.PRIMARY_BLUE);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 40));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON);
        btn.setBackground(AppColors.SURFACE);
        btn.setForeground(AppColors.PRIMARY_TEXT);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new EmptyBorder(9, 16, 9, 16)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 40));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON);
        btn.setBackground(AppColors.DANGER);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 40));
        return btn;
    }

    public static JButton createSmallButton(String text, Color bg, Color fg, boolean bordered) {
        JButton btn = new JButton(text);
        btn.setFont(SMALL_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(bordered);
        if (bordered) {
            btn.setBorder(new CompoundBorder(
                new LineBorder(AppColors.BORDER, 1),
                new EmptyBorder(5, 10, 5, 10)
            ));
        } else {
            btn.setBorder(new EmptyBorder(6, 11, 6, 11));
        }
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        styleTextField(field);
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleTextField(field);
        return field;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(AppColors.PRIMARY_TEXT);
        field.setBackground(AppColors.FIELD_BG);
        field.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        field.setMargin(new Insets(4, 6, 4, 6));
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(BODY);
        area.setForeground(AppColors.PRIMARY_TEXT);
        area.setBackground(AppColors.FIELD_BG);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(BODY);
        combo.setBackground(AppColors.SURFACE);
        combo.setForeground(AppColors.PRIMARY_TEXT);
        combo.setPreferredSize(new Dimension(260, 38));
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppColors.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_BOLD);
        label.setForeground(AppColors.PRIMARY_TEXT);
        return label;
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text);
        badge.setFont(BADGE);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    public static JScrollPane createCleanScrollPane(JPanel content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(AppColors.SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static JPanel createPageHeader(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(AppColors.BACKGROUND);
        panel.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(PAGE_TITLE);
        titleLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(HELPER);
        subLbl.setForeground(AppColors.SECONDARY_TEXT);

        panel.add(titleLbl, BorderLayout.NORTH);
        panel.add(subLbl, BorderLayout.SOUTH);
        return panel;
    }

    public static JPanel createEmptyState(String message) {
        JPanel empty = new JPanel(new BorderLayout());
        empty.setBackground(AppColors.SURFACE);
        empty.setBorder(new EmptyBorder(32, 16, 32, 16));
        JLabel lbl = new JLabel(message, JLabel.CENTER);
        lbl.setFont(BODY);
        lbl.setForeground(AppColors.SECONDARY_TEXT);
        empty.add(lbl, BorderLayout.CENTER);
        return empty;
    }
}
