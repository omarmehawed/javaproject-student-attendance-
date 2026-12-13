/*
 * Purpose: Attendly Attendance Reports panel with 4 KPI cards, filters, high-absence badges, and report.txt export.
 * Owner: <teammate name>
 */
package gui;

import dao.CourseDAO;
import dao.ReportDAO;
import dao.ReportDAO.CourseReportRow;
import dao.ReportDAO.StudentReportRow;
import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Course;
import model.Student;

public final class ReportsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String EXPORT_FILE_NAME = "report.txt";

    private final ReportDAO reportDAO = new ReportDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    private final JTextField courseFilterField = new JTextField(10);
    private final JTextField deptFilterField = new JTextField(12);
    private final JTextField searchField = new JTextField(14);
    private final JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
    private final JPanel tableContainer = new JPanel();
    private final JLabel pageInfoLabel = new JLabel("");
    private final JLabel pageNumLabel = new JLabel("");
    private final RoundedButton prevBtn = UiStyle.createSecondaryButton("Previous", UiStyle.loadIcon("left_ink.png"));
    private final RoundedButton nextBtn = UiStyle.createSecondaryButton("Next", UiStyle.loadIcon("right_ink.png"));

    private List<CourseReportRow> currentRows = new ArrayList<CourseReportRow>();
    private HashMap<Integer, String> studentDeptMap = new HashMap<Integer, String>();
    private String lastExportText = "";
    private int currentPage = 1;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedButton exportBtn = UiStyle.createSecondaryButton("Export report.txt");
        exportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { exportReport(); }
        });

        JPanel heading = UiStyle.createPageHeading(
                "Attendance Reports",
                "Review attendance rates and identify students with high absence levels.",
                exportBtn);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        page.add(buildFilterCard());
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        metricsPanel.setOpaque(false);
        metricsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));
        page.add(metricsPanel);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        RoundedPanel tableCard = UiStyle.createSurfaceCard();
        tableCard.add(UiStyle.createCardSectionHeader(
                "Student Attendance Summary",
                "Absence % is computed as absent / (present + absent) over closed sessions. Threshold: > 25%.",
                null, null), BorderLayout.NORTH);

        tableContainer.setBackground(UiStyle.SURFACE);
        tableContainer.setLayout(new BoxLayout(tableContainer, BoxLayout.Y_AXIS));
        tableCard.add(tableContainer, BorderLayout.CENTER);
        tableCard.add(buildPaginationFooter(), BorderLayout.SOUTH);

        page.add(tableCard);
        add(UiStyle.createCleanScrollPane(page), BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            studentDeptMap = new HashMap<Integer, String>();
            for (Student s : studentDAO.getAllStudents()) {
                studentDeptMap.put(Integer.valueOf(s.getId()), s.getDepartment());
            }
            loadAndFilterReport();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not generate report: " + e.getMessage());
        }
    }

    private RoundedPanel buildFilterCard() {
        RoundedPanel card = UiStyle.createSurfaceCard();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        JPanel bar = new JPanel(new GridLayout(1, 4, 12, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(14, 16, 14, 16));

        bar.add(UiStyle.createLabeledInput("Course (ID or Code, blank=All)", courseFilterField));
        bar.add(UiStyle.createLabeledInput("Department", deptFilterField));
        bar.add(UiStyle.createLabeledInput("Search (Name or Student ID)", searchField));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        actions.setOpaque(false);
        RoundedButton applyBtn = UiStyle.createPrimaryButton("Generate");
        RoundedButton studentBtn = UiStyle.createSecondaryButton("By Student ID");

        applyBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentPage = 1;
                refreshData();
            }
        });
        studentBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showSingleStudentPopup();
            }
        });
        actions.add(applyBtn);
        actions.add(studentBtn);
        bar.add(actions);
        card.add(bar, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPaginationFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(10, 16, 10, 16));

        pageInfoLabel.setFont(UiStyle.FONT_BODY);
        pageInfoLabel.setForeground(UiStyle.MUTED);
        inner.add(pageInfoLabel, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        pageNumLabel.setFont(UiStyle.FONT_BODY);
        pageNumLabel.setForeground(UiStyle.MUTED);

        prevBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentPage > 1) { currentPage--; renderTablePage(); }
            }
        });
        nextBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int totalPages = Math.max(1, (int) Math.ceil(currentRows.size() / (double) UiStyle.PAGE_SIZE));
                if (currentPage < totalPages) { currentPage++; renderTablePage(); }
            }
        });
        controls.add(prevBtn);
        controls.add(pageNumLabel);
        controls.add(nextBtn);
        inner.add(controls, BorderLayout.EAST);
        footer.add(inner, BorderLayout.CENTER);
        return footer;
    }

    private void loadAndFilterReport() throws SQLException {
        String courseQ = courseFilterField.getText().trim().toLowerCase();
        String deptQ = deptFilterField.getText().trim().toLowerCase();
        String searchQ = searchField.getText().trim().toLowerCase();

        List<Course> courses = courseDAO.getAllCourses();
        List<Course> matchedCourses = new ArrayList<Course>();
        for (Course c : courses) {
            if (courseQ.isEmpty()
                    || c.getCourseCode().toLowerCase().equals(courseQ)
                    || String.valueOf(c.getId()).equals(courseQ)) {
                matchedCourses.add(c);
            }
        }

        // Aggregate per student across matched courses (or single course when filtered)
        HashMap<Integer, String> names = new HashMap<Integer, String>();
        HashMap<Integer, int[]> stats = new HashMap<Integer, int[]>(); // [closed, present, absent]
        int totalClosedSessions = 0;

        for (Course c : matchedCourses) {
            List<CourseReportRow> rows = reportDAO.getCourseReport(c.getId());
            int courseClosed = 0;
            for (CourseReportRow r : rows) {
                if (r.getTotalClosedSessions() > courseClosed) {
                    courseClosed = r.getTotalClosedSessions();
                }
                String dept = studentDeptMap.get(Integer.valueOf(r.getStudentId()));
                boolean matchDept = deptQ.isEmpty() || (dept != null && dept.toLowerCase().contains(deptQ));
                boolean matchSearch = searchQ.isEmpty()
                        || r.getStudentName().toLowerCase().contains(searchQ)
                        || String.valueOf(r.getStudentId()).equals(searchQ);
                if (matchDept && matchSearch) {
                    Integer sid = Integer.valueOf(r.getStudentId());
                    names.put(sid, r.getStudentName());
                    int[] arr = stats.get(sid);
                    if (arr == null) {
                        arr = new int[3];
                        stats.put(sid, arr);
                    }
                    arr[0] += r.getTotalClosedSessions();
                    arr[1] += r.getPresentCount();
                    arr[2] += r.getAbsentCount();
                }
            }
            totalClosedSessions += courseClosed;
        }

        currentRows = new ArrayList<CourseReportRow>();
        int sumPresent = 0;
        int sumAbsent = 0;
        int flagged = 0;
        for (Integer sid : stats.keySet()) {
            int[] arr = stats.get(sid);
            CourseReportRow row = new CourseReportRow(sid.intValue(), names.get(sid), arr[0], arr[1], arr[2]);
            currentRows.add(row);
            sumPresent += arr[1];
            sumAbsent += arr[2];
            if (row.isHighAbsence()) {
                flagged++;
            }
        }

        // Sort descending by absence percentage
        for (int i = 0; i < currentRows.size(); i++) {
            for (int j = i + 1; j < currentRows.size(); j++) {
                if (currentRows.get(j).getAbsencePercentage() > currentRows.get(i).getAbsencePercentage()) {
                    CourseReportRow tmp = currentRows.get(i);
                    currentRows.set(i, currentRows.get(j));
                    currentRows.set(j, tmp);
                }
            }
        }

        String avgRate = (sumPresent + sumAbsent == 0)
                ? "-"
                : String.format("%.1f%%", (sumPresent * 100.0) / (sumPresent + sumAbsent));

        metricsPanel.removeAll();
        metricsPanel.add(UiStyle.createMetricCard("Total Students",
                String.valueOf(currentRows.size()), "students_blue.png", "blue"));
        metricsPanel.add(UiStyle.createMetricCard("Total Completed Sessions",
                String.valueOf(totalClosedSessions), "sessions_dark.png", "dark"));
        metricsPanel.add(UiStyle.createMetricCard("Students Above Absence Limit",
                String.valueOf(flagged), "warning_orange.png", "orange"));
        metricsPanel.add(UiStyle.createMetricCard("Average Attendance Rate",
                avgRate, "attendance_green.png", "green"));
        metricsPanel.revalidate();
        metricsPanel.repaint();

        buildExportText(flagged);
        renderTablePage();
    }

    private void buildExportText(int flaggedCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("ATTENDANCE REPORT SUMMARY (Threshold > ")
          .append((int) ReportDAO.HIGH_ABSENCE_PERCENT).append("%)\n");
        sb.append(String.format("%-6s %-22s %-8s %-9s %-8s %-10s%n",
                "ID", "STUDENT NAME", "CLOSED", "PRESENT", "ABSENT", "ABSENT %"));
        sb.append("---------------------------------------------------------------------------\n");
        for (CourseReportRow r : currentRows) {
            String flag = r.isHighAbsence() ? "  <-- HIGH ABSENCE" : "";
            sb.append(String.format("%-6d %-22s %-8d %-9d %-8d %6.1f%%%s%n",
                    r.getStudentId(), r.getStudentName(), r.getTotalClosedSessions(),
                    r.getPresentCount(), r.getAbsentCount(), r.getAbsencePercentage(), flag));
        }
        sb.append("---------------------------------------------------------------------------\n");
        sb.append("Flagged students: ").append(flaggedCount).append(" / ").append(currentRows.size()).append("\n");
        lastExportText = sb.toString();
    }

    private void renderTablePage() {
        tableContainer.removeAll();
        tableContainer.add(buildHeaderRow());

        int total = currentRows.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) UiStyle.PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        if (total == 0) {
            tableContainer.add(UiStyle.createEmptyState("No attendance records match the current filters."));
            pageInfoLabel.setText("0 records");
        } else {
            int start = (currentPage - 1) * UiStyle.PAGE_SIZE;
            int end = Math.min(start + UiStyle.PAGE_SIZE, total);
            for (int i = start; i < end; i++) {
                tableContainer.add(buildReportRow(currentRows.get(i)));
            }
            pageInfoLabel.setText("Showing " + (start + 1) + "-" + end + " of " + total);
        }

        pageNumLabel.setText(currentPage + " / " + totalPages);
        prevBtn.setEnabled(currentPage > 1);
        nextBtn.setEnabled(currentPage < totalPages);
        tableContainer.revalidate();
        tableContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 100, 240, 130, 100, 100, 120, 230 };

    private JPanel buildHeaderRow() {
        String[] cols = { "Student ID", "Student Name", "Total Sessions", "Present", "Absences", "Absence %", "Status" };
        java.awt.Component[] cells = new java.awt.Component[cols.length];
        for (int i = 0; i < cols.length; i++) {
            cells[i] = makeCell(cols[i], true, UiStyle.MUTED, i == 0 ? 16 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildReportRow(CourseReportRow r) {
        int recorded = r.getPresentCount() + r.getAbsentCount();
        String pctText = (recorded == 0) ? "-" : String.format("%.1f%%", r.getAbsencePercentage());

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 11));
        badgeWrap.setOpaque(false);
        if (recorded == 0) {
            badgeWrap.add(UiStyle.createBadge("No sessions", "neutral"));
        } else if (r.isHighAbsence()) {
            badgeWrap.add(UiStyle.createBadge("Above limit", "orange"));
        } else {
            badgeWrap.add(UiStyle.createBadge("Normal", "neutral"));
        }

        java.awt.Component[] cells = {
            makeCell("#" + r.getStudentId(), false, UiStyle.MUTED, 16),
            makeCell(r.getStudentName(), true, UiStyle.INK, 6),
            makeCell(String.valueOf(recorded), false, UiStyle.INK, 6),
            makeCell(String.valueOf(r.getPresentCount()), false, UiStyle.INK, 6),
            makeCell(String.valueOf(r.getAbsentCount()), false, UiStyle.INK, 6),
            makeCell(pctText, r.isHighAbsence(),
                    r.isHighAbsence() ? UiStyle.ABSENT : UiStyle.INK, 6),
            badgeWrap
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, UiStyle.TABLE_ROW_HEIGHT, false);
    }

    private void showSingleStudentPopup() {
        String raw = searchField.getText().trim();
        int studentId;
        try {
            studentId = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, "Enter a numeric Student ID in the Search box first.");
            return;
        }
        try {
            Student st = studentDAO.getStudentById(studentId);
            if (st == null) {
                UiStyle.showWarning(this, "Student #" + studentId + " not found.");
                return;
            }
            List<StudentReportRow> rows = reportDAO.getStudentReport(studentId);
            StringBuilder sb = new StringBuilder();
            sb.append("Student: ").append(st.getName()).append(" (#").append(st.getId()).append(")\n\n");
            for (StudentReportRow r : rows) {
                sb.append(r.getCourseCode()).append(" - ").append(r.getCourseName())
                  .append(" | Present: ").append(r.getPresentCount())
                  .append(" | Absent: ").append(r.getAbsentCount())
                  .append(" | Absence: ").append(String.format("%.1f%%", r.getAbsencePercentage()))
                  .append(r.isHighAbsence() ? " [ABOVE LIMIT]\n" : "\n");
            }
            if (rows.isEmpty()) {
                sb.append("Not enrolled in any course.");
            }
            UiStyle.showInfo(this, sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load student report: " + e.getMessage());
        }
    }

    private void exportReport() {
        if (lastExportText.trim().isEmpty()) {
            UiStyle.showWarning(this, "No report data to export.");
            return;
        }
        File outFile = new File(EXPORT_FILE_NAME);
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write(lastExportText);
            UiStyle.showInfo(this, "Report exported to " + outFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not export report: " + e.getMessage());
        }
    }

    private JLabel makeCell(String text, boolean bold, java.awt.Color color, int leftPad) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bold ? UiStyle.FONT_TABLE_BOLD : UiStyle.FONT_TABLE);
        lbl.setForeground(color);
        lbl.setBorder(new EmptyBorder(0, leftPad, 0, 6));
        return lbl;
    }
}
