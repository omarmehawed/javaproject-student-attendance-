/*
 * Purpose: Reusable JPanel subclass that paints rounded corners and an optional 1px border.
 * Owner: <teammate name>
 */
package gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public final class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final int cornerRadius;
    private final Color fillColor;
    private final Color borderColor;

    // Creates a rounded panel with a background color and an optional border color (null = no border).
    public RoundedPanel(int cornerRadius, Color fillColor, Color borderColor) {
        super();
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false); // Let our custom paintComponent draw the rounded background cleanly.
    }

    // Convenience constructor that also sets a layout manager.
    public RoundedPanel(LayoutManager layout, int cornerRadius, Color fillColor, Color borderColor) {
        this(cornerRadius, fillColor, borderColor);
        setLayout(layout);
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Use Graphics2D with antialiasing so rounded corners look smooth instead of jagged.
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        if (fillColor != null) {
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
        }

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius * 2, cornerRadius * 2);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
