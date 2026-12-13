package ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

/**
 * Reusable KPI summary card for the Overview dashboard.
 */
public class StatCardPanel extends JPanel {
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public StatCardPanel(String title, String initialValue, String subtitle, Color accentColor) {
        setLayout(new BorderLayout());
        setBackground(AppColors.SURFACE);
        setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new MatteBorder(3, 0, 0, 0, accentColor)
        ));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(AppColors.SURFACE);
        inner.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppStyles.CARD_TITLE);
        titleLbl.setForeground(AppColors.SECONDARY_TEXT);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(AppStyles.STAT_VALUE);
        valueLabel.setForeground(AppColors.PRIMARY_TEXT);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(AppStyles.HELPER);
        subtitleLabel.setForeground(AppColors.SECONDARY_TEXT);

        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(8));
        inner.add(valueLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(subtitleLabel);

        add(inner, BorderLayout.CENTER);
        setPreferredSize(new Dimension(200, 118));
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }
}
