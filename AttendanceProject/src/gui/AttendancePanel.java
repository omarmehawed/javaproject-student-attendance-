/*
 * Purpose: Attendly Attendance Management panel with Present/Absent controls and Mark All Present.
 * Owner: <teammate name>
 */
package gui;

import dao.AttendanceDAO;
import dao.CourseDAO;
import dao.SessionDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Attendance;
import model.AttendanceStatus;
import model.Course;
import model.DuplicateAttendanceException;
import model.Session;
import model.Student;

public final class AttendancePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final SessionDAO sessionDAO = new SessionDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    private final JTextField sessionIdField = new JTextField(10);
    private final JLabel sessionDateValue = new JLabel("-");
    private final JLabel openHintLabel = new JLabel("");
    private final JLabel statusFeedback = new JLabel("Load an Open session to record attendance.");
    private final JPanel rosterContainer = new JPanel();
    private final RoundedButton markAllBtn = UiStyle.createSecondaryButton("Mark All Present",
            UiStyle.loadIcon("check_ink.png"));

    private Session loadedSession = null;

    public AttendancePanel() {
        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heading = UiStyle.createPageHeading(
                "Attendance Management",
                "Record and review student attendance for an open session.",
                null);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        page.add(buildSelectorCard());
        page.add(Box.createRigidArea(new Dimension(0, 18)));
        page.add(buildRosterCard());

        add(UiStyle.createCleanScrollPane(page), BorderLayout.CENTER);
        refreshData();
    }

    public void loadSessionById(int sessionId) {
        sessionIdField.setText(String.valueOf(sessionId));
        loadSelectedSession();
    }

    public void refreshData() {
        try {
            List<Session> open = sessionDAO.getOpenSessions();
            if (open.isEmpty()) {
                openHintLabel.setText("No open sessions right now. Create one in Sessions.");
                loadedSession = null;
                sessionDateValue.setText("-");
                renderRoster();
            } else {
                StringBuilder sb = new StringBuilder("Open Sessions: ");
                for (int i = 0; i < open.size(); i++) {
                    if (i > 0) {
                        sb.append("  |  ");
                    }
                    Session s = open.get(i);
                    sb.append("#").append(s.getId()).append(" (Course ").append(s.getCourseId())
                      .append(", ").append(s.getSessionDate()).append(")");
                }
                openHintLabel.setText(sb.toString());
                if (loadedSession == null) {
                    sessionIdField.setText(String.valueOf(open.get(0).getId()));
                    loadSelectedSession();
                } else {
                    loadSelectedSession();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load open sessions: " + e.getMessage());
        }
    }

    private RoundedPanel buildSelectorCard() {
        RoundedPanel card = UiStyle.createSurfaceCard();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);

        grid.add(UiStyle.createLabeledInput("Open Session ID", sessionIdField));

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        btnWrap.setOpaque(false);
        RoundedButton loadBtn = UiStyle.createPrimaryButton("Load Session");
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { loadSelectedSession(); }
        });
        btnWrap.add(loadBtn);
        grid.add(btnWrap);

        JPanel dateWrap = new JPanel(new BorderLayout(0, 6));
        dateWrap.setOpaque(false);
        JLabel dateLbl = new JLabel("Session Date");
        dateLbl.setFont(UiStyle.FONT_BODY_BOLD);
        dateLbl.setForeground(UiStyle.INK);
        RoundedPanel dateBox = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10),
                UiStyle.RADIUS_CONTROL, UiStyle.WORKSPACE_BG, UiStyle.LINE);
        dateBox.setPreferredSize(new Dimension(200, UiStyle.CONTROL_HEIGHT));
        dateBox.add(new JLabel(UiStyle.loadIcon("sessions_muted.png")));
        sessionDateValue.setFont(UiStyle.FONT_BODY);
        sessionDateValue.setForeground(UiStyle.INK);
        dateBox.add(sessionDateValue);
        dateWrap.add(dateLbl, BorderLayout.NORTH);
        dateWrap.add(dateBox, BorderLayout.CENTER);
        grid.add(dateWrap);

        openHintLabel.setFont(UiStyle.FONT_TABLE);
        openHintLabel.setForeground(UiStyle.MUTED);

        content.add(grid, BorderLayout.CENTER);
        content.add(openHintLabel, BorderLayout.SOUTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel buildRosterCard() {
        RoundedPanel card = UiStyle.createSurfaceCard();

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel h2 = new JLabel("Session Attendance");
        h2.setFont(UiStyle.FONT_SECTION_TITLE);
        h2.setForeground(UiStyle.INK);
        JLabel sub = new JLabel("One record per student and session. Click Present or Absent to record.");
        sub.setFont(UiStyle.FONT_BODY);
        sub.setForeground(UiStyle.MUTED);
        titleBox.add(h2);
        titleBox.add(sub);
        top.add(titleBox, BorderLayout.WEST);

        markAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { markAllPresent(); }
        });
        top.add(markAllBtn, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        rosterContainer.setBackground(UiStyle.SURFACE);
        rosterContainer.setLayout(new BoxLayout(rosterContainer, BoxLayout.Y_AXIS));
        card.add(rosterContainer, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 12));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        statusFeedback.setFont(UiStyle.FONT_BODY);
        statusFeedback.setForeground(UiStyle.MUTED);
        footer.add(statusFeedback);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void loadSelectedSession() {
        String raw = sessionIdField.getText().trim();
        if (raw.isEmpty()) {
            UiStyle.showWarning(this, "Please enter an Open Session ID.");
            return;
        }
        int sessionId;
        try {
            sessionId = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, "Session ID must be a valid integer.");
            return;
        }

        try {
            Session s = sessionDAO.getSessionById(sessionId);
            if (s == null) {
                UiStyle.showWarning(this, "Session #" + sessionId + " was not found.");
                loadedSession = null;
                sessionDateValue.setText("-");
                renderRoster();
                return;
            }
            if (!"Open".equalsIgnoreCase(s.getStatus())) {
                UiStyle.showWarning(this, "Session #" + sessionId + " is Closed and cannot be edited.");
                loadedSession = null;
                sessionDateValue.setText(s.getSessionDate().toString() + " (Closed)");
                renderRoster();
                return;
            }
            loadedSession = s;
            Course c = courseDAO.getCourseById(s.getCourseId());
            String courseLabel = (c != null) ? (c.getCourseCode() + " · ") : "";
            sessionDateValue.setText(courseLabel + s.getSessionDate().toString());
            statusFeedback.setForeground(UiStyle.MUTED);
            statusFeedback.setText("Loaded Open Session #" + s.getId() + ".");
            renderRoster();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load session: " + e.getMessage());
        }
    }

    private void renderRoster() throws SQLException {
        rosterContainer.removeAll();
        rosterContainer.add(buildRosterHeader());

        markAllBtn.setEnabled(loadedSession != null);

        if (loadedSession == null) {
            rosterContainer.add(UiStyle.createEmptyState("Select an Open session above to view its roster."));
        } else {
            List<Student> enrolled = courseDAO.getStudentsOfCourse(loadedSession.getCourseId());
            HashMap<Integer, AttendanceStatus> statusMap = buildStatusMap(loadedSession.getId());
            if (enrolled.isEmpty()) {
                rosterContainer.add(UiStyle.createEmptyState("No students are enrolled in this course."));
            } else {
                for (Student st : enrolled) {
                    rosterContainer.add(buildRosterRow(st, statusMap.get(Integer.valueOf(st.getId()))));
                }
            }
        }
        rosterContainer.revalidate();
        rosterContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 100, 240, 230, 170, 280 };

    private JPanel buildRosterHeader() {
        String[] cols = { "Student ID", "Student Name", "Department", "Current Status", "Mark Attendance" };
        java.awt.Component[] cells = new java.awt.Component[cols.length];
        for (int i = 0; i < cols.length; i++) {
            cells[i] = makeCell(cols[i], true, UiStyle.MUTED, i == 0 ? 18 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildRosterRow(final Student st, AttendanceStatus currentStatus) {
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 11));
        badgeWrap.setOpaque(false);
        if (currentStatus == AttendanceStatus.PRESENT) {
            badgeWrap.add(UiStyle.createBadge("Present", "green"));
        } else if (currentStatus == AttendanceStatus.ABSENT) {
            badgeWrap.add(UiStyle.createBadge("Absent", "red"));
        } else {
            badgeWrap.add(UiStyle.createBadge("Not marked", "neutral"));
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);
        RoundedButton presentBtn = new RoundedButton("Present", null, 6,
                UiStyle.PRESENT_TINT, UiStyle.PRESENT, UiStyle.PRESENT_TEXT, java.awt.Color.WHITE, null, null);
        presentBtn.setFont(UiStyle.FONT_BADGE);
        presentBtn.setBorder(new EmptyBorder(6, 12, 6, 12));

        RoundedButton absentBtn = UiStyle.createSmallRowButton("Absent", true);

        presentBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { markStudent(st.getId(), AttendanceStatus.PRESENT); }
        });
        absentBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { markStudent(st.getId(), AttendanceStatus.ABSENT); }
        });

        actions.add(presentBtn);
        actions.add(absentBtn);

        java.awt.Component[] cells = {
            makeCell("#" + st.getId(), false, UiStyle.MUTED, 18),
            makeCell(st.getName(), true, UiStyle.INK, 6),
            makeCell(st.getDepartment(), false, UiStyle.MUTED, 6),
            badgeWrap,
            actions
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 50, false);
    }

    private void markStudent(int studentId, AttendanceStatus status) {
        if (loadedSession == null) {
            return;
        }
        try {
            attendanceDAO.markAttendance(studentId, loadedSession.getId(), status);
            statusFeedback.setForeground(UiStyle.PRESENT_TEXT);
            statusFeedback.setText("Recorded student #" + studentId + " as " + status.toDbValue() + ".");
            renderRoster();
        } catch (DuplicateAttendanceException e) {
            statusFeedback.setForeground(UiStyle.ABSENT);
            statusFeedback.setText(e.getMessage());
            UiStyle.showWarning(this, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, e.getMessage());
        }
    }

    private void markAllPresent() {
        if (loadedSession == null) {
            return;
        }
        try {
            List<Student> enrolled = courseDAO.getStudentsOfCourse(loadedSession.getCourseId());
            HashMap<Integer, AttendanceStatus> existing = buildStatusMap(loadedSession.getId());
            int count = 0;
            for (Student st : enrolled) {
                if (!existing.containsKey(Integer.valueOf(st.getId()))) {
                    try {
                        attendanceDAO.markAttendance(st.getId(), loadedSession.getId(), AttendanceStatus.PRESENT);
                        count++;
                    } catch (DuplicateAttendanceException ignored) {
                        // Already marked; skip safely.
                    }
                }
            }
            statusFeedback.setForeground(UiStyle.PRESENT_TEXT);
            statusFeedback.setText("Marked " + count + " remaining student(s) as Present.");
            renderRoster();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not mark all present: " + e.getMessage());
        }
    }

    private HashMap<Integer, AttendanceStatus> buildStatusMap(int sessionId) throws SQLException {
        HashMap<Integer, AttendanceStatus> map = new HashMap<Integer, AttendanceStatus>();
        List<Attendance> records = attendanceDAO.getAttendanceOfSession(sessionId);
        for (Attendance a : records) {
            map.put(Integer.valueOf(a.getStudentId()), a.getStatus());
        }
        return map;
    }

    private JLabel makeCell(String text, boolean bold, java.awt.Color color, int leftPad) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bold ? UiStyle.FONT_TABLE_BOLD : UiStyle.FONT_TABLE);
        lbl.setForeground(color);
        lbl.setBorder(new EmptyBorder(0, leftPad, 0, 6));
        return lbl;
    }
}
