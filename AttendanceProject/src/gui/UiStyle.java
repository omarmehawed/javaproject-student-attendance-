/*
 * Purpose: Central Attendly Figma design tokens, icons, and reusable Swing component builders.
 * Owner: <teammate name>
 */
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

public class UiStyle {

    // --- Attendly Figma Color Palette ---
    public static final Color NAVY = new Color(0x102A43);
    public static final Color BLUE = new Color(0x2563EB);
    public static final Color DARK_BLUE = new Color(0x173B67);
    public static final Color TEAL = new Color(0x18A6A6);
    public static final Color WORKSPACE_BG = new Color(0xF4F7FB);
    public static final Color SURFACE = Color.WHITE;
    public static final Color INK = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color LINE = new Color(0xE2E8F0);

    public static final Color PRESENT = new Color(0x16A34A);
    public static final Color PRESENT_TEXT = new Color(0x166534);
    public static final Color PRESENT_TINT = new Color(0xDCFCE7);
    public static final Color ABSENT = new Color(0xDC2626);
    public static final Color ABSENT_HOVER = new Color(0x991B1B);
    public static final Color ABSENT_TINT = new Color(0xFEECEC);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color WARNING_TEXT = new Color(0x92400E);
    public static final Color WARNING_TINT = new Color(0xFFF4E3);
    public static final Color BLUE_TINT = new Color(0xEAF1FF);
    public static final Color TEAL_TINT = new Color(0xE4F6F6);
    public static final Color TEAL_TEXT = new Color(0x126468);
    public static final Color DARK_TINT = new Color(0xEEF2FF);

    public static final Color SIDEBAR_MUTED = new Color(0xBACDE0);
    public static final Color SIDEBAR_TEXT = new Color(0xD5E2EE);
    public static final Color SIDEBAR_DIVIDER = new Color(0x2A435B);

    // --- Typography (Figma: Arial / SansSerif) ---
    public static final String FONT_NAME = "Arial";
    public static final Font FONT_BRAND = new Font(FONT_NAME, Font.BOLD, 23);
    public static final Font FONT_METRIC = new Font(FONT_NAME, Font.BOLD, 27);
    public static final Font FONT_PAGE_TITLE = new Font(FONT_NAME, Font.BOLD, 26);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_NAME, Font.BOLD, 18);
    public static final Font FONT_BODY = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_TABLE = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font FONT_TABLE_BOLD = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font FONT_BADGE = new Font(FONT_NAME, Font.BOLD, 12);

    // --- Radii & Dimensions (exact Figma tokens) ---
    public static final int RADIUS_CARD = 12;
    public static final int RADIUS_LOGO = 10;
    public static final int RADIUS_TILE = 9;
    public static final int RADIUS_CONTROL = 8;
    public static final int RADIUS_PILL = 14;

    public static final int WINDOW_WIDTH = 1366;
    public static final int WINDOW_HEIGHT = 768;
    public static final int MIN_WIDTH = 1100;
    public static final int MIN_HEIGHT = 680;
    public static final int SIDEBAR_WIDTH = 230;
    public static final int TOPBAR_HEIGHT = 64;
    public static final int CONTROL_HEIGHT = 44;
    public static final int TABLE_ROW_HEIGHT = 47;
    public static final int PAGE_SIZE = 8;

    public static final String DB_DOWN_MESSAGE =
            "Cannot connect to MySQL. Make sure MySQL is running and the settings in DBConnection.java are correct.";

    private static boolean assetsWarningShown = false;

    // --- Icon Loader (relative path from project root: assets/<file>) ---
    public static ImageIcon loadIcon(String filename) {
        File assetsDir = new File("assets");
        if (!assetsDir.isDirectory()) {
            if (!assetsWarningShown) {
                assetsWarningShown = true;
                System.err.println("Warning: 'assets/' folder not found. Start the app from the project root.");
            }
            return null;
        }
        File file = new File(assetsDir, filename);
        if (file.exists()) {
            return new ImageIcon(file.getPath());
        }
        return null;
    }

    // --- Attendly Brand Logo + Name ---
    public static JPanel createBrandPanel(boolean onDarkBackground) {
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), RADIUS_LOGO, BLUE, null);
        iconBox.setPreferredSize(new Dimension(40, 40));
        JLabel iconLabel = new JLabel(loadIcon("logo_white.png"));
        iconBox.add(iconLabel);

        JLabel name = new JLabel("Attendly");
        name.setFont(FONT_BRAND);
        name.setForeground(onDarkBackground ? Color.WHITE : NAVY);
        name.setBorder(new EmptyBorder(0, 12, 0, 0));

        brand.add(iconBox);
        brand.add(name);
        return brand;
    }

    // --- Rounded Card Surface ---
    public static RoundedPanel createSurfaceCard() {
        return new RoundedPanel(new BorderLayout(), RADIUS_CARD, SURFACE, LINE);
    }

    // --- Page Heading (Title + Subtitle + optional right CTA button) ---
    public static JPanel createPageHeading(String title, String subtitle, JButton actionButton) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_PAGE_TITLE);
        titleLabel.setForeground(INK);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_BODY);
        subLabel.setForeground(MUTED);
        subLabel.setBorder(new EmptyBorder(4, 0, 0, 0));

        left.add(titleLabel);
        left.add(subLabel);
        row.add(left, BorderLayout.CENTER);

        if (actionButton != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
            right.setOpaque(false);
            right.add(actionButton);
            row.add(right, BorderLayout.EAST);
        }
        return row;
    }

    // --- KPI Metric Card (Overview, Courses, Reports) ---
    public static RoundedPanel createMetricCard(String labelText, String valueText,
                                                String iconFile, String tone) {
        RoundedPanel card = new RoundedPanel(RADIUS_CARD, SURFACE, LINE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        Color tintBg = BLUE_TINT;
        if ("teal".equals(tone)) {
            tintBg = TEAL_TINT;
        } else if ("dark".equals(tone)) {
            tintBg = DARK_TINT;
        } else if ("green".equals(tone)) {
            tintBg = PRESENT_TINT;
        } else if ("orange".equals(tone)) {
            tintBg = WARNING_TINT;
        }

        RoundedPanel tile = new RoundedPanel(new GridBagLayout(), RADIUS_TILE, tintBg, null);
        tile.setPreferredSize(new Dimension(36, 36));
        tile.setMaximumSize(new Dimension(36, 36));
        tile.setAlignmentX(Component.LEFT_ALIGNMENT);
        tile.add(new JLabel(loadIcon(iconFile)));

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BODY);
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(12, 0, 4, 0));

        JLabel value = new JLabel(valueText);
        value.setFont(FONT_METRIC);
        value.setForeground(INK);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(tile);
        card.add(label);
        card.add(value);
        return card;
    }

    // --- Pill Status Badge with 6px colored dot ---
    public static RoundedPanel createBadge(String text, String tone) {
        Color bg = WORKSPACE_BG;
        Color fg = MUTED;
        Color dot = MUTED;
        if ("green".equals(tone)) {
            bg = PRESENT_TINT;
            fg = PRESENT_TEXT;
            dot = PRESENT;
        } else if ("blue".equals(tone)) {
            bg = BLUE_TINT;
            fg = BLUE;
            dot = BLUE;
        } else if ("red".equals(tone)) {
            bg = ABSENT_TINT;
            fg = ABSENT;
            dot = ABSENT;
        } else if ("orange".equals(tone)) {
            bg = WARNING_TINT;
            fg = WARNING_TEXT;
            dot = WARNING;
        }

        RoundedPanel pill = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 6, 3), RADIUS_PILL, bg, null);
        RoundedPanel dotPanel = new RoundedPanel(3, dot, null);
        dotPanel.setPreferredSize(new Dimension(6, 6));

        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BADGE);
        lbl.setForeground(fg);

        pill.add(dotPanel);
        pill.add(lbl);
        return pill;
    }

    // --- Circular Initials Avatar ---
    public static RoundedPanel createAvatar(String fullName, int colorIndex, boolean headerSize) {
        Color[] bgs = { DARK_TINT, TEAL_TINT, BLUE_TINT, WORKSPACE_BG };
        Color[] fgs = { DARK_BLUE, TEAL_TEXT, BLUE, DARK_BLUE };
        int idx = Math.abs(colorIndex) % bgs.length;
        int size = headerSize ? 36 : 32;

        RoundedPanel circle = new RoundedPanel(new GridBagLayout(), size / 2, bgs[idx], null);
        circle.setPreferredSize(new Dimension(size, size));
        circle.setMinimumSize(new Dimension(size, size));
        circle.setMaximumSize(new Dimension(size, size));

        JLabel lbl = new JLabel(extractInitials(fullName));
        lbl.setFont(new Font(FONT_NAME, Font.BOLD, headerSize ? 14 : 12));
        lbl.setForeground(fgs[idx]);
        circle.add(lbl);
        return circle;
    }

    public static String extractInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "A";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    // --- Buttons (Figma variants: Primary, Secondary, Danger, Text, Compact) ---
    public static RoundedButton createPrimaryButton(String text) {
        return createPrimaryButton(text, null);
    }

    public static RoundedButton createPrimaryButton(String text, Icon icon) {
        RoundedButton btn = new RoundedButton(text, icon, RADIUS_CONTROL,
                BLUE, DARK_BLUE, Color.WHITE, Color.WHITE, BLUE, DARK_BLUE);
        btn.setFont(FONT_BODY_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, CONTROL_HEIGHT));
        return btn;
    }

    public static RoundedButton createSecondaryButton(String text) {
        return createSecondaryButton(text, null);
    }

    public static RoundedButton createSecondaryButton(String text, Icon icon) {
        RoundedButton btn = new RoundedButton(text, icon, RADIUS_CONTROL,
                SURFACE, WORKSPACE_BG, INK, INK, LINE, MUTED);
        btn.setFont(FONT_BODY_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, CONTROL_HEIGHT));
        return btn;
    }

    public static RoundedButton createDangerButton(String text) {
        RoundedButton btn = new RoundedButton(text, null, RADIUS_CONTROL,
                ABSENT, ABSENT_HOVER, Color.WHITE, Color.WHITE, ABSENT, ABSENT_HOVER);
        btn.setFont(FONT_BODY_BOLD);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, CONTROL_HEIGHT));
        return btn;
    }

    public static RoundedButton createTextButton(String text, Icon icon) {
        RoundedButton btn = new RoundedButton(text, icon, RADIUS_CONTROL,
                SURFACE, BLUE_TINT, BLUE, DARK_BLUE, null, null);
        btn.setFont(FONT_BODY_BOLD);
        btn.setHorizontalTextPosition(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        return btn;
    }

    public static RoundedButton createSmallRowButton(String text, boolean danger) {
        RoundedButton btn;
        if (danger) {
            btn = new RoundedButton(text, null, 6,
                    ABSENT_TINT, ABSENT, ABSENT, Color.WHITE, null, null);
        } else {
            btn = new RoundedButton(text, null, 6,
                    WORKSPACE_BG, BLUE_TINT, INK, BLUE, LINE, BLUE);
        }
        btn.setFont(FONT_BADGE);
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        return btn;
    }

    public static RoundedButton createSegmentButton(String text, boolean active) {
        RoundedButton btn = new RoundedButton(text, null, RADIUS_CONTROL,
                active ? BLUE : SURFACE,
                active ? DARK_BLUE : WORKSPACE_BG,
                active ? Color.WHITE : INK,
                active ? Color.WHITE : INK,
                active ? BLUE : LINE,
                active ? DARK_BLUE : MUTED);
        btn.setFont(FONT_TABLE_BOLD);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        return btn;
    }

    public static void setSegmentActive(RoundedButton btn, boolean active) {
        btn.updateColors(
                active ? BLUE : SURFACE,
                active ? DARK_BLUE : WORKSPACE_BG,
                active ? Color.WHITE : INK,
                active ? Color.WHITE : INK,
                active ? BLUE : LINE,
                active ? DARK_BLUE : MUTED);
    }

    // --- Styled Inputs (44px height, 1px #E2E8F0 border, #2563EB border on focus) ---
    public static void styleInput(final JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(INK);
        field.setBackground(SURFACE);
        field.setCaretColor(INK);
        field.setBorder(new CompoundBorder(
                new LineBorder(LINE, 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, CONTROL_HEIGHT));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, CONTROL_HEIGHT));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                        new LineBorder(BLUE, 2, true),
                        new EmptyBorder(8, 11, 8, 11)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                        new LineBorder(LINE, 1, true),
                        new EmptyBorder(9, 12, 9, 12)));
            }
        });
    }

    public static JPanel createLabeledInput(String labelText, JTextField field) {
        styleInput(field);
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(INK);
        JPanel fieldHolder = new JPanel(new BorderLayout());
        fieldHolder.setOpaque(false);
        fieldHolder.add(field, BorderLayout.NORTH);
        box.add(label, BorderLayout.NORTH);
        box.add(fieldHolder, BorderLayout.CENTER);
        return box;
    }

    // --- Pixel-Aligned Custom Table Row Helper (replaces JTable inside lectures) ---
    public static JPanel buildAlignedRow(Component[] cells, int[] colWidths, int rowHeight, boolean isHeader) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(isHeader ? WORKSPACE_BG : SURFACE);
        row.setBorder(isHeader
                ? new MatteBorder(1, 0, 1, 0, LINE)
                : new MatteBorder(0, 0, 1, 0, LINE));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, rowHeight));
        row.setPreferredSize(new Dimension(1020, rowHeight));

        for (int i = 0; i < cells.length; i++) {
            JPanel slot = new JPanel(new BorderLayout());
            slot.setOpaque(false);
            slot.setPreferredSize(new Dimension(colWidths[i], rowHeight));
            slot.setMinimumSize(new Dimension(colWidths[i], rowHeight));
            slot.add(cells[i], BorderLayout.CENTER);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = i;
            gbc.gridy = 0;
            gbc.weightx = colWidths[i];
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            row.add(slot, gbc);
        }
        return row;
    }

    // --- Empty State Panel for Custom Tables ---
    public static JPanel createEmptyState(String message) {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBorder(new EmptyBorder(36, 16, 36, 16));

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), RADIUS_CONTROL, WORKSPACE_BG, null);
        iconBox.setPreferredSize(new Dimension(40, 40));
        iconBox.setMaximumSize(new Dimension(40, 40));
        iconBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconBox.add(new JLabel(loadIcon("inbox_muted.png")));

        JLabel title = new JLabel("No records to display");
        title.setFont(FONT_BODY_BOLD);
        title.setForeground(INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(12, 0, 4, 0));

        JLabel desc = new JLabel(message);
        desc.setFont(FONT_BODY);
        desc.setForeground(MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(iconBox);
        wrap.add(title);
        wrap.add(desc);
        return wrap;
    }

    // --- Section Header inside a Card (Icon tile + Title + Subtitle) ---
    public static JPanel createCardSectionHeader(String title, String subtitle, String iconFile, Color tileBg) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));

        if (iconFile != null) {
            RoundedPanel tile = new RoundedPanel(new GridBagLayout(), RADIUS_CONTROL, tileBg, null);
            tile.setPreferredSize(new Dimension(36, 36));
            tile.add(new JLabel(loadIcon(iconFile)));
            header.add(tile, BorderLayout.WEST);
        }

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(FONT_SECTION_TITLE);
        t.setForeground(INK);
        JLabel s = new JLabel(subtitle);
        s.setFont(FONT_BODY);
        s.setForeground(MUTED);
        s.setBorder(new EmptyBorder(2, 0, 0, 0));
        text.add(t);
        text.add(s);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    // --- ScrollPane wrapper with clean borderless look ---
    public static JScrollPane createCleanScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new EmptyBorder(0, 0, 0, 0));
        sp.getViewport().setBackground(WORKSPACE_BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // --- Dialog Helpers ---
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
