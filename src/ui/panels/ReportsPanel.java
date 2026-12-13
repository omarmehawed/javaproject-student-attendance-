package ui.panels;

import dao.CourseDAO;
import dao.ReportDAO;
import models.Course;
import models.ReportRow;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Attendance Reports screen: course-filtered student absence report.
 * Highlights students with absence percentage strictly greater than 25% in red.
 */
public class ReportsPanel extends JPanel {
    private final CourseDAO courseDAO = new CourseDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JTextField searchField = AppStyles.createTextField(18);
    private final JLabel summaryLabel = new JLabel("Select a course to generate the attendance report.");
    private final JPanel listContainer = new JPanel();

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Attendance Reports",
            "Only CLOSED sessions on or after enrollment date are counted. Absence > 25% is highlighted in red (exactly 25% is within limit)."
        ), BorderLayout.NORTH);
        top.add(buildFilterBar(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel card = AppStyles.createCardPanel();

        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setBackground(AppColors.SURFACE);
        summaryLabel.setFont(AppStyles.BODY_BOLD);
        summaryLabel.setForeground(AppColors.DARK_BLUE);
        summaryLabel.setBorder(new EmptyBorder(0, 0, 12, 0));
        cardTop.add(summaryLabel, BorderLayout.NORTH);
        cardTop.add(buildHeaderRow(), BorderLayout.SOUTH);
        card.add(cardTop, BorderLayout.NORTH);

        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(AppColors.SURFACE);
        card.add(AppStyles.createCleanScrollPane(listContainer), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppColors.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        loadCourses();
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setBackground(AppColors.BACKGROUND);

        AppStyles.styleComboBox(courseCombo);
        searchField.setPreferredSize(new Dimension(210, 38));

        JButton filterBtn = AppStyles.createPrimaryButton("Generate Report");
        JButton clearBtn = AppStyles.createSecondaryButton("Clear Search");

        courseCombo.addActionListener(e -> loadReport());
        filterBtn.addActionListener(e -> loadReport());
        searchField.addActionListener(e -> loadReport());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadReport();
        });

        bar.add(AppStyles.createFormLabel("Course:"));
        bar.add(courseCombo);
        bar.add(AppStyles.createFormLabel("Student:"));
        bar.add(searchField);
        bar.add(filterBtn);
        bar.add(clearBtn);
        return bar;
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("Student ID"), 0, 0.12);
        addCell(row, headerLabel("Student Name"), 1, 0.28);
        addCell(row, headerLabel("Counted Sessions"), 2, 0.16);
        addCell(row, headerLabel("Absences"), 3, 0.12);
        addCell(row, headerLabel("Absence %"), 4, 0.16);
        addCell(row, headerLabel("Status"), 5, 0.16);
        return row;
    }

    private JLabel headerLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppStyles.CARD_TITLE);
        lbl.setForeground(AppColors.SECONDARY_TEXT);
        return lbl;
    }

    private void addCell(JPanel row, java.awt.Component comp, int col, double weight) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = col;
        gbc.gridy = 0;
        gbc.weightx = weight;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 10, 10, 10);
        row.add(comp, gbc);
    }

    private void loadCourses() {
        courseCombo.removeAllItems();
        try {
            List<Course> courses = courseDAO.getAllCourses();
            for (int i = 0; i < courses.size(); i++) {
                courseCombo.addItem(courses.get(i));
            }
            if (courses.isEmpty()) {
                listContainer.removeAll();
                listContainer.add(AppStyles.createEmptyState("No courses available to report."));
                summaryLabel.setText("No courses found.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load courses: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReport() {
        listContainer.removeAll();
        Course course = (Course) courseCombo.getSelectedItem();
        if (course == null) {
            return;
        }
        try {
            List<ReportRow> rows = reportDAO.getCourseReport(course.getCourseId(), searchField.getText());
            if (rows.isEmpty()) {
                summaryLabel.setText(course.getCourseCode() + " — 0 matching enrolled students.");
                listContainer.add(AppStyles.createEmptyState(
                    "No enrolled students found for this filter."
                ));
            } else {
                int atRiskCount = 0;
                for (int i = 0; i < rows.size(); i++) {
                    ReportRow r = rows.get(i);
                    if (r.isAtRisk()) {
                        atRiskCount++;
                    }
                    listContainer.add(buildReportRow(r));
                }
                listContainer.add(Box.createVerticalGlue());
                summaryLabel.setText(
                    course.getCourseCode() + " (" + course.getCourseName() + ")  —  "
                    + rows.size() + " student(s) listed  |  " + atRiskCount + " at risk (> 25% absence)"
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error loading report: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load report: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildReportRow(ReportRow r) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(r.isAtRisk() ? new java.awt.Color(0xFFF5F5) : AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel idLbl = new JLabel(String.valueOf(r.getStudentId()));
        idLbl.setFont(AppStyles.BODY_BOLD);
        idLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel nameLbl = new JLabel(r.getStudentName());
        nameLbl.setFont(AppStyles.BODY_BOLD);
        nameLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel sessionsLbl = new JLabel(String.valueOf(r.getCountedSessions()));
        sessionsLbl.setFont(AppStyles.BODY);
        sessionsLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel absLbl = new JLabel(String.valueOf(r.getAbsenceCount()));
        absLbl.setFont(AppStyles.BODY);
        absLbl.setForeground(r.isAtRisk() ? AppColors.DANGER : AppColors.PRIMARY_TEXT);

        JLabel pctLbl = new JLabel(r.getFormattedPercentage());
        pctLbl.setFont(r.isAtRisk() ? AppStyles.BODY_BOLD : AppStyles.BODY);
        pctLbl.setForeground(r.isAtRisk() ? AppColors.DANGER : AppColors.PRIMARY_TEXT);

        JLabel statusBadge;
        if (r.getCountedSessions() == 0) {
            statusBadge = AppStyles.createBadge("No Sessions", AppColors.TABLE_HEADER_BG, AppColors.SECONDARY_TEXT);
        } else if (r.isAtRisk()) {
            statusBadge = AppStyles.createBadge("Warning (>25%)", AppColors.ERROR_TINT, AppColors.DANGER);
        } else {
            statusBadge = AppStyles.createBadge("Good", AppColors.COMPLETED_TINT, AppColors.SUCCESS);
        }

        addCell(row, idLbl, 0, 0.12);
        addCell(row, nameLbl, 1, 0.28);
        addCell(row, sessionsLbl, 2, 0.16);
        addCell(row, absLbl, 3, 0.12);
        addCell(row, pctLbl, 4, 0.16);
        addCell(row, statusBadge, 5, 0.16);
        return row;
    }
}
