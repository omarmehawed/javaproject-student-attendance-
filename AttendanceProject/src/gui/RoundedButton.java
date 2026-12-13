/*
 * Purpose: Reusable JButton subclass with rounded corners and hover states matching the Figma design.
 * Owner: <teammate name>
 */
package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

public final class RoundedButton extends JButton {
    private static final long serialVersionUID = 1L;

    private final int cornerRadius;
    private Color normalBg;
    private Color hoverBg;
    private Color normalFg;
    private Color hoverFg;
    private Color borderColor;
    private Color hoverBorderColor;
    private boolean hovered;

    public RoundedButton(String text, Icon icon, int cornerRadius,
                         Color normalBg, Color hoverBg,
                         Color normalFg, Color hoverFg,
                         Color borderColor, Color hoverBorderColor) {
        super(text, icon);
        this.cornerRadius = cornerRadius;
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.normalFg = normalFg;
        this.hoverFg = hoverFg;
        this.borderColor = borderColor;
        this.hoverBorderColor = hoverBorderColor;
        this.hovered = false;

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(normalFg);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setIconTextGap(8);

        // Anonymous inner class (Lecture 9) for hover visual feedback.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    setForeground(RoundedButton.this.hoverFg);
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                setForeground(RoundedButton.this.normalFg);
                repaint();
            }
        });
    }

    // Allows toggling active/inactive styles (used for sidebar items and segmented filter buttons).
    public void updateColors(Color normalBg, Color hoverBg, Color normalFg, Color hoverFg,
                             Color borderColor, Color hoverBorderColor) {
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.normalFg = normalFg;
        this.hoverFg = hoverFg;
        this.borderColor = borderColor;
        this.hoverBorderColor = hoverBorderColor;
        setForeground(hovered && isEnabled() ? hoverFg : normalFg);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        Color bgToUse;
        Color borderToUse;
        if (!isEnabled()) {
            bgToUse = UiStyle.WORKSPACE_BG;
            borderToUse = UiStyle.LINE;
            setForeground(UiStyle.MUTED);
        } else if (hovered) {
            bgToUse = hoverBg;
            borderToUse = hoverBorderColor;
        } else {
            bgToUse = normalBg;
            borderToUse = borderColor;
        }

        if (bgToUse != null) {
            g2.setColor(bgToUse);
            g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
        }
        if (borderToUse != null) {
            g2.setColor(borderToUse);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
