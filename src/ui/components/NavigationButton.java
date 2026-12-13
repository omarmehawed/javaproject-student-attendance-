package ui.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Sidebar navigation button styled for Attendly's Deep Navy sidebar.
 */
public class NavigationButton extends JButton {
    private boolean active;
    private final boolean dangerStyle;

    public NavigationButton(String label, boolean dangerStyle) {
        super(label);
        this.dangerStyle = dangerStyle;
        this.active = false;

        setFont(AppStyles.BUTTON);
        setHorizontalAlignment(SwingConstants.LEFT);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorderPainted(false);
        setBorder(new EmptyBorder(10, 18, 10, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        setPreferredSize(new Dimension(200, 42));

        applyStyle(false);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) {
                    applyStyle(true);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) {
                    applyStyle(false);
                }
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        applyStyle(false);
    }

    private void applyStyle(boolean hovered) {
        if (active) {
            setBackground(AppColors.PRIMARY_BLUE);
            setForeground(Color.WHITE);
        } else if (dangerStyle) {
            setBackground(hovered ? AppColors.DANGER : AppColors.DEEP_NAVY);
            setForeground(hovered ? Color.WHITE : new Color(0xFCA5A5));
        } else {
            setBackground(hovered ? AppColors.SIDEBAR_HOVER : AppColors.DEEP_NAVY);
            setForeground(hovered ? Color.WHITE : AppColors.SIDEBAR_TEXT);
        }
    }
}
