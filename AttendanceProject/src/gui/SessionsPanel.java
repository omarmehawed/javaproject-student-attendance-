/*
 * Purpose: Attendly Sessions Management panel with status filter, paged table, and close transaction.
 * Owner: <teammate name>
 */
package gui;

import dao.CourseDAO;
import dao.SessionDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Course;
import model.Session;
import model.Teacher;

public final class SessionsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final MainFrame mainFrame;
    private final Teacher currentTeacher;
    private final SessionDAO sessionDAO = new SessionDAO();
    private final CourseDAO courseDAO = new CourseDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // Filter controls
    private final JTextField courseFilterField = new JTextField(10);
    private final JTextField dateFilterField = new JTextField(10);
    private final RoundedButton allStatusBtn = UiStyle.createSegmentButton("All", true);
    private final RoundedButton openStatusBtn = UiStyle.createSegmentButton("Open", false);
    private final RoundedButton closedStatusBtn = UiStyle.createSegmentButton("Closed", false);
    private String selectedStatus = "All";

    private final JPanel tableContainer = new JPanel();
    private final JLabel pageInfoLabel = new JLabel("");
    private final JLabel pageNumLabel = new JLabel("");
    private final RoundedButton prevBtn = UiStyle.createSecondaryButton("Previous", UiStyle.loadIcon("left_ink.png"));
    private final RoundedButton nextBtn = UiStyle.createSecondaryButton("Next", UiStyle.loadIcon("right_ink.png"));

    // Create form controls
    private final JTextField createCourseIdField = new JTextField(12);
    private final JTextField createDateField = new JTextField(12);
    private final JTextField createStartField = new JTextField(10);
    private final JTextField createEndField = new JTextField(10);
    private final JLabel courseHintLabel = new JLabel("");

    private List<Session> allSessions = new ArrayList<Session>();
    private List<Session> filteredSessions = new ArrayList<Session>();
    private HashMap<Integer, Course> courseMap = new HashMap<Integer, Course>();
    private int currentPage = 1;

    public SessionsPanel(MainFrame mainFrame, Teacher teacher) {
        this.mainFrame = mainFrame;
        this.currentTeacher = teacher;

        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        cards.setBackground(UiStyle.WORKSPACE_BG);
        cards.add(buildListView(), "LIST");
        cards.add(buildCreateFormView(), "CREATE");
        add(cards, BorderLayout.CENTER);

        refreshData();
    }

    public void openCreateForm() {
        createCourseIdField.setText("");
        createDateField.setText(LocalDate.now().toString());
        createStartField.setText("09:00");
        createEndField.setText("10:30");
        updateCourseHint();
        cardLayout.show(cards, "CREATE");
    }

    public void refreshData() {
        try {
            List<Course> courses = courseDAO.getAllCourses();
            courseMap = new HashMap<Integer, Course>();
            allSessions = new ArrayList<Session>();
            for (Course c : courses) {
                courseMap.put(Integer.valueOf(c.getId()), c);
                for (Session s : sessionDAO.getSessionsOfCourse(c.getId())) {
                    allSessions.add(s);
                }
            }
            // Sort newest first by date, then ID descending
            for (int i = 0; i < allSessions.size(); i++) {
                for (int j = i + 1; j < allSessions.size(); j++) {
                    Session a = allSessions.get(i);
                    Session b = allSessions.get(j);
                    if (b.getSessionDate().isAfter(a.getSessionDate())
                            || (b.getSessionDate().equals(a.getSessionDate()) && b.getId() > a.getId())) {
                        allSessions.set(i, b);
                        allSessions.set(j, a);
                    }
                }
            }
            updateCourseHint();
            applyFiltersAndRender();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load sessions: " + e.getMessage());
        }
    }

    private void updateCourseHint() {
        StringBuilder sb = new StringBuilder("Available Courses: ");
        boolean first = true;
        for (Course c : courseMap.values()) {
            if (!first) {
                sb.append("   |   ");
            }
            sb.append("ID ").append(c.getId()).append(": ").append(c.getCourseCode());
            first = false;
        }
        courseHintLabel.setText(sb.toString());
    }

    private JPanel buildListView() {
        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedButton createBtn = UiStyle.createPrimaryButton("Create Session", UiStyle.loadIcon("plus_white.png"));
        createBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openCreateForm(); }
        });

        JPanel heading = UiStyle.createPageHeading(
                "Sessions Management",
                "Create and manage class sessions for each course.",
                createBtn);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 20)));

        RoundedPanel tableCard = UiStyle.createSurfaceCard();
        tableCard.add(buildFilterBar(), BorderLayout.NORTH);

        tableContainer.setBackground(UiStyle.SURFACE);
        tableContainer.setLayout(new BoxLayout(tableContainer, BoxLayout.Y_AXIS));
        tableCard.add(tableContainer, BorderLayout.CENTER);
        tableCard.add(buildPaginationFooter(), BorderLayout.SOUTH);

        page.add(tableCard);

        JPanel host = new JPanel(new BorderLayout());
        host.setBackground(UiStyle.WORKSPACE_BG);
        host.add(UiStyle.createCleanScrollPane(page), BorderLayout.CENTER);
        return host;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        bar.setOpaque(false);

        JPanel courseBox = UiStyle.createLabeledInput("Course (Code or ID)", courseFilterField);
        courseBox.setPreferredSize(new Dimension(180, 68));
        JPanel dateBox = UiStyle.createLabeledInput("Date (yyyy-MM-dd)", dateFilterField);
        dateBox.setPreferredSize(new Dimension(170, 68));

        JPanel statusWrap = new JPanel(new BorderLayout(0, 6));
        statusWrap.setOpaque(false);
        JLabel statusLbl = new JLabel("Status");
        statusLbl.setFont(UiStyle.FONT_BODY_BOLD);
        statusLbl.setForeground(UiStyle.INK);
        JPanel segs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        segs.setOpaque(false);

        allStatusBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { setStatusFilter("All"); }
        });
        openStatusBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { setStatusFilter("Open"); }
        });
        closedStatusBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { setStatusFilter("Closed"); }
        });
        segs.add(allStatusBtn);
        segs.add(openStatusBtn);
        segs.add(closedStatusBtn);
        statusWrap.add(statusLbl, BorderLayout.NORTH);
        statusWrap.add(segs, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        actions.setOpaque(false);
        RoundedButton filterBtn = UiStyle.createPrimaryButton("Filter");
        RoundedButton resetBtn = UiStyle.createSecondaryButton("Reset");
        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentPage = 1;
                applyFiltersAndRender();
            }
        });
        resetBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                courseFilterField.setText("");
                dateFilterField.setText("");
                setStatusFilter("All");
            }
        });
        actions.add(filterBtn);
        actions.add(resetBtn);

        bar.add(courseBox);
        bar.add(dateBox);
        bar.add(statusWrap);
        bar.add(actions);
        return bar;
    }

    private void setStatusFilter(String status) {
        selectedStatus = status;
        UiStyle.setSegmentActive(allStatusBtn, "All".equals(status));
        UiStyle.setSegmentActive(openStatusBtn, "Open".equals(status));
        UiStyle.setSegmentActive(closedStatusBtn, "Closed".equals(status));
        currentPage = 1;
        applyFiltersAndRender();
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
                int totalPages = Math.max(1, (int) Math.ceil(filteredSessions.size() / (double) UiStyle.PAGE_SIZE));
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

    private void applyFiltersAndRender() {
        String courseQ = courseFilterField.getText().trim().toLowerCase();
        String dateQ = dateFilterField.getText().trim();

        filteredSessions = new ArrayList<Session>();
        for (Session s : allSessions) {
            Course c = courseMap.get(Integer.valueOf(s.getCourseId()));
            String code = (c != null) ? c.getCourseCode().toLowerCase() : "";
            String cname = (c != null) ? c.getCourseName().toLowerCase() : "";
            boolean matchCourse = courseQ.isEmpty()
                    || code.contains(courseQ)
                    || cname.contains(courseQ)
                    || String.valueOf(s.getCourseId()).equals(courseQ);
            boolean matchDate = dateQ.isEmpty() || s.getSessionDate().toString().contains(dateQ);
            boolean matchStatus = "All".equals(selectedStatus) || selectedStatus.equalsIgnoreCase(s.getStatus());
            if (matchCourse && matchDate && matchStatus) {
                filteredSessions.add(s);
            }
        }
        renderTablePage();
    }

    private void renderTablePage() {
        tableContainer.removeAll();
        tableContainer.add(buildHeaderRow());

        int total = filteredSessions.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) UiStyle.PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        if (total == 0) {
            tableContainer.add(UiStyle.createEmptyState("No sessions match the current selection."));
            pageInfoLabel.setText("0 records");
        } else {
            int start = (currentPage - 1) * UiStyle.PAGE_SIZE;
            int end = Math.min(start + UiStyle.PAGE_SIZE, total);
            for (int i = start; i < end; i++) {
                tableContainer.add(buildSessionRow(filteredSessions.get(i)));
            }
            pageInfoLabel.setText("Showing " + (start + 1) + "-" + end + " of " + total);
        }

        pageNumLabel.setText(currentPage + " / " + totalPages);
        prevBtn.setEnabled(currentPage > 1);
        nextBtn.setEnabled(currentPage < totalPages);
        tableContainer.revalidate();
        tableContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 90, 230, 140, 100, 100, 130, 230 };

    private JPanel buildHeaderRow() {
        String[] headers = { "Session ID", "Course", "Date", "Start", "End", "Status", "Actions" };
        java.awt.Component[] cells = new java.awt.Component[headers.length];
        for (int i = 0; i < headers.length; i++) {
            cells[i] = makeCell(headers[i], true, UiStyle.MUTED, i == 0 ? 16 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildSessionRow(final Session s) {
        Course c = courseMap.get(Integer.valueOf(s.getCourseId()));
        String code = (c != null) ? c.getCourseCode() : ("Course #" + s.getCourseId());
        String cname = (c != null) ? c.getCourseName() : "";

        JPanel courseCell = new JPanel();
        courseCell.setOpaque(false);
        courseCell.setLayout(new BoxLayout(courseCell, BoxLayout.Y_AXIS));
        courseCell.setBorder(new EmptyBorder(8, 6, 8, 4));
        JLabel c1 = new JLabel(code);
        c1.setFont(UiStyle.FONT_TABLE_BOLD);
        c1.setForeground(UiStyle.INK);
        JLabel c2 = new JLabel(cname);
        c2.setFont(UiStyle.FONT_BADGE);
        c2.setForeground(UiStyle.MUTED);
        courseCell.add(c1);
        courseCell.add(c2);

        boolean open = "Open".equalsIgnoreCase(s.getStatus());
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 12));
        badgeWrap.setOpaque(false);
        badgeWrap.add(UiStyle.createBadge(open ? "Open" : "Closed", open ? "blue" : "green"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        actions.setOpaque(false);
        RoundedButton attBtn = UiStyle.createSmallRowButton("Attendance", false);
        attBtn.setEnabled(open);
        attBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.openAttendanceForSession(s.getId());
            }
        });
        RoundedButton closeBtn = UiStyle.createSmallRowButton("Close", true);
        closeBtn.setEnabled(open);
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmAndCloseSession(s);
            }
        });
        actions.add(attBtn);
        actions.add(closeBtn);

        java.awt.Component[] cells = {
            makeCell("#" + s.getId(), false, UiStyle.MUTED, 16),
            courseCell,
            makeCell(s.getSessionDate().toString(), false, UiStyle.MUTED, 6),
            makeCell(s.getStartTime().toString(), false, UiStyle.INK, 6),
            makeCell(s.getEndTime().toString(), false, UiStyle.INK, 6),
            badgeWrap,
            actions
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 54, false);
    }

    private JPanel buildCreateFormView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UiStyle.WORKSPACE_BG);

        RoundedPanel formCard = UiStyle.createSurfaceCard();
        formCard.setPreferredSize(new Dimension(600, 420));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));
        JLabel title = new JLabel("Create Session");
        title.setFont(UiStyle.FONT_SECTION_TITLE);
        title.setForeground(UiStyle.INK);
        title.setBorder(new EmptyBorder(16, 20, 16, 20));
        header.add(title, BorderLayout.WEST);

        RoundedButton backBtn = UiStyle.createSecondaryButton("Back to List");
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cardLayout.show(cards, "LIST"); }
        });
        JPanel bw = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bw.setOpaque(false);
        bw.add(backBtn);
        header.add(bw, BorderLayout.EAST);
        formCard.add(header, BorderLayout.NORTH);

        JPanel bodyWrap = new JPanel(new BorderLayout(0, 12));
        bodyWrap.setOpaque(false);
        bodyWrap.setBorder(new EmptyBorder(20, 20, 20, 20));

        courseHintLabel.setFont(UiStyle.FONT_TABLE);
        courseHintLabel.setForeground(UiStyle.MUTED);
        bodyWrap.add(courseHintLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 14));
        grid.setOpaque(false);
        grid.add(UiStyle.createLabeledInput("Course ID *", createCourseIdField));
        grid.add(UiStyle.createLabeledInput("Session Date (yyyy-MM-dd) *", createDateField));
        grid.add(UiStyle.createLabeledInput("Start Time (HH:mm) *", createStartField));
        grid.add(UiStyle.createLabeledInput("End Time (HH:mm) *", createEndField));
        bodyWrap.add(grid, BorderLayout.CENTER);
        formCard.add(bodyWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        RoundedButton cancelBtn = UiStyle.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cardLayout.show(cards, "LIST"); }
        });
        RoundedButton submitBtn = UiStyle.createPrimaryButton("Create Session");
        submitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleCreateSession(); }
        });
        footer.add(cancelBtn);
        footer.add(submitBtn);
        formCard.add(footer, BorderLayout.SOUTH);

        outer.add(formCard);
        return outer;
    }

    private void handleCreateSession() {
        int courseId;
        try {
            courseId = Integer.parseInt(createCourseIdField.getText().trim());
            if (courseId <= 0) {
                UiStyle.showWarning(this, "Course ID must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, "Course ID must be a valid integer.");
            return;
        }

        LocalDate date;
        LocalTime start;
        LocalTime end;
        try {
            date = LocalDate.parse(createDateField.getText().trim());
        } catch (DateTimeParseException e) {
            UiStyle.showWarning(this, "Invalid date format. Please use yyyy-MM-dd.");
            return;
        }
        try {
            start = LocalTime.parse(createStartField.getText().trim());
            end = LocalTime.parse(createEndField.getText().trim());
        } catch (DateTimeParseException e) {
            UiStyle.showWarning(this, "Invalid time format. Please use HH:mm (e.g. 09:00).");
            return;
        }
        if (!end.isAfter(start)) {
            UiStyle.showWarning(this, "End time must be after start time.");
            return;
        }

        try {
            Session created = sessionDAO.startSession(courseId, currentTeacher.getId(), date, start, end);
            UiStyle.showInfo(this, "Session #" + created.getId()
                    + " created.\nToken: " + created.getQrToken());
            cardLayout.show(cards, "LIST");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not create session: " + e.getMessage());
        }
    }

    private void confirmAndCloseSession(Session s) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Closing session #" + s.getId()
                        + " will automatically record 'Absent' for all unmarked enrolled students.\n"
                        + "Closed sessions can no longer be edited. Continue?",
                "Confirm Close Session", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int absentCount = sessionDAO.closeSession(s.getId());
            UiStyle.showInfo(this, "Session #" + s.getId() + " closed.\n"
                    + absentCount + " unmarked student(s) were automatically recorded as Absent.");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not close session: " + e.getMessage());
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
