package com.example.sinavsorulari;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
public class AssignmentFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();
    private MainFrame parent;

    private JComboBox<String> cmbTeacher;
    private JLabel            lblTeacherInfo;
    private JLabel            lblCurrentLoad;
    private JLabel            lblLoadBar;

    private JList<String>            listAvailable;
    private DefaultListModel<String> availableModel;

    private JList<String>            listTeacherCourses;
    private DefaultListModel<String> teacherCoursesModel;

    private JCheckBox chkCompatible;
    private JComboBox<String> cmbFilterDept;

    private JTextArea txtNotes;

    private JLabel lblTotalHours;
    private JLabel lblAvgCredit;

    private JTable            assignTable;
    private DefaultTableModel assignTableModel;

    public AssignmentFrame(MainFrame parent) {
        this.parent = parent;
        setTitle("Course Assignment Management");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        initComponents();
        refreshTeacherCombo();
        loadAssignmentTable();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { goBack(); }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(100, 50, 150));
        bar.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel lbl = new JLabel("  Course Assignment Management");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);

        JButton back = new JButton("Back to Dashboard");
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(70, 20, 110));
        back.setFocusPainted(false);
        back.addActionListener(e -> goBack());

        User u = ds.getLoggedInUser();
        JLabel ul = new JLabel(u != null ? "User: " + u.getUsername() : "");
        ul.setForeground(new Color(220, 190, 255));
        ul.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        bar.add(lbl,  BorderLayout.WEST);
        bar.add(ul,   BorderLayout.CENTER);
        bar.add(back, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(8, 10, 4, 10));

        JPanel topRow = new JPanel(new GridLayout(1, 2, 10, 0));
        topRow.add(buildTeacherPanel());
        topRow.add(buildCourseListsPanel());
        topRow.setPreferredSize(new Dimension(0, 290));

        p.add(topRow,                 BorderLayout.NORTH);
        p.add(buildAssignmentTable(), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTeacherPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new TitledBorder("Select Teacher"));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 6, 4, 6);
        g.weightx = 1.0; g.gridx = 0;

        g.gridy = 0; top.add(new JLabel("Teacher:"), g);
        g.gridy = 1; cmbTeacher = new JComboBox<>(); top.add(cmbTeacher, g);

        g.gridy = 2;
        lblTeacherInfo = new JLabel(" ");
        lblTeacherInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblTeacherInfo.setForeground(new Color(60, 60, 120));
        top.add(lblTeacherInfo, g);

        g.gridy = 3;
        lblCurrentLoad = new JLabel(" ");
        lblCurrentLoad.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(lblCurrentLoad, g);

        g.gridy = 4;
        lblLoadBar = new JLabel(" ");
        lblLoadBar.setFont(new Font("Monospaced", Font.PLAIN, 14));
        lblLoadBar.setForeground(new Color(30, 90, 180));
        top.add(lblLoadBar, g);

        g.gridy = 5;
        chkCompatible = new JCheckBox("Show only matching-department courses", false);
        chkCompatible.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        top.add(chkCompatible, g);

        p.add(top, BorderLayout.NORTH);

        // Stats
        JPanel stats = new JPanel(new GridLayout(2, 2, 4, 4));
        stats.setBorder(new TitledBorder("Teacher Stats"));
        stats.add(new JLabel("  Total hrs/week:"));
        lblTotalHours = new JLabel("0");
        lblTotalHours.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stats.add(lblTotalHours);
        stats.add(new JLabel("  Avg course credit:"));
        lblAvgCredit = new JLabel("0.00");
        lblAvgCredit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stats.add(lblAvgCredit);
        p.add(stats, BorderLayout.CENTER);

        // Notes
        JPanel notesPanel = new JPanel(new BorderLayout());
        notesPanel.setBorder(new TitledBorder("Assignment Notes"));
        txtNotes = new JTextArea(3, 20);
        txtNotes.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtNotes.setLineWrap(true); txtNotes.setWrapStyleWord(true);
        notesPanel.add(new JScrollPane(txtNotes), BorderLayout.CENTER);
        p.add(notesPanel, BorderLayout.SOUTH);

        cmbTeacher.addActionListener(e -> onTeacherSelected());
        chkCompatible.addActionListener(e -> refreshAvailableCourses());
        return p;
    }

    private JPanel buildCourseListsPanel() {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));

        // Unassigned courses
        JPanel leftPanel = new JPanel(new BorderLayout(4, 4));
        leftPanel.setBorder(new TitledBorder(
                "Unassigned Courses (double-click to assign)"));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        filterRow.add(new JLabel("Dept:"));
        cmbFilterDept = new JComboBox<>(new String[]{
                "All","Computer Science","Mathematics","Physics","Chemistry",
                "Biology","Engineering","Literature","History"
        });
        cmbFilterDept.setPreferredSize(new Dimension(140, 24));
        cmbFilterDept.addActionListener(e -> refreshAvailableCourses());
        filterRow.add(cmbFilterDept);
        leftPanel.add(filterRow, BorderLayout.NORTH);

        availableModel = new DefaultListModel<>();
        listAvailable  = new JList<>(availableModel);
        listAvailable.setFont(new Font("Monospaced", Font.PLAIN, 11));
        listAvailable.setFixedCellHeight(20);
        listAvailable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) doAssign();
            }
        });
        leftPanel.add(new JScrollPane(listAvailable), BorderLayout.CENTER);

        // Teacher's courses
        JPanel rightPanel = new JPanel(new BorderLayout(4, 4));
        rightPanel.setBorder(new TitledBorder(
                "Teacher's Courses (double-click to unassign)"));

        teacherCoursesModel = new DefaultListModel<>();
        listTeacherCourses  = new JList<>(teacherCoursesModel);
        listTeacherCourses.setFont(new Font("Monospaced", Font.PLAIN, 11));
        listTeacherCourses.setFixedCellHeight(20);
        listTeacherCourses.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) doUnassign();
            }
        });
        rightPanel.add(new JScrollPane(listTeacherCourses), BorderLayout.CENTER);

        p.add(leftPanel);
        p.add(rightPanel);
        return p;
    }

    private JPanel buildAssignmentTable() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new TitledBorder("Assignment History"));

        String[] cols = {"Assignment ID","Teacher","Course","Date","Status","Notes"};
        assignTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        assignTable = new JTable(assignTableModel);
        assignTable.setRowHeight(22);
        assignTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        assignTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));

        int[] widths = {90,160,160,90,70,200};
        for (int i = 0; i < widths.length; i++)
            assignTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        p.add(new JScrollPane(assignTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bar.setBackground(new Color(240, 235, 255));

        JButton btnAssign   = btn("Assign",    new Color(40, 130, 60));
        JButton btnUnassign = btn("Unassign",  new Color(190, 40, 40));
        JButton btnRefresh  = btn("Refresh",   new Color(60, 80, 170));
        JButton btnReport   = btn("Report",    new Color(130, 100, 30));

        bar.add(btnAssign); bar.add(btnUnassign);
        bar.add(btnRefresh); bar.add(btnReport);

        btnAssign.addActionListener(e   -> doAssign());
        btnUnassign.addActionListener(e -> doUnassign());
        btnRefresh.addActionListener(e  -> {
            refreshTeacherCombo();
            refreshAvailableCourses();
            loadAssignmentTable();
        });
        btnReport.addActionListener(e -> showReport());
        return bar;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(130, 34));
        return b;
    }

    // ── Data helpers ───────────────────────────────────────────

    private void refreshTeacherCombo() {
        cmbTeacher.removeAllItems();
        for (Teacher t : ds.getTeachers())
            cmbTeacher.addItem(t.getTeacherId() + " - " + t.getFullName()
                    + " [" + t.getDepartment() + "]"
                    + (t.isActive() ? "" : " (INACTIVE)"));
    }

    private void onTeacherSelected() {
        try {
            Teacher t = getSelectedTeacher();
            if (t == null) { clearTeacherInfo(); return; }

            lblTeacherInfo.setText(t.getTitle() + " | " + t.getDepartment()
                    + " | " + t.getEmail());
            lblCurrentLoad.setText("Load: " + t.getAssignedCourses().size()
                    + " / " + t.getMaxCourseLoad() + " courses");

            int max = t.getMaxCourseLoad(), cur = t.getAssignedCourses().size();
            StringBuilder bar = new StringBuilder("[");
            for (int i = 0; i < max; i++) bar.append(i < cur ? "█" : "░");
            bar.append("]");
            lblLoadBar.setText(bar.toString());
            lblLoadBar.setForeground(cur >= max ? Color.RED
                    : new Color(30, 120, 30));

            teacherCoursesModel.clear();
            for (Course c : t.getAssignedCourses())
                teacherCoursesModel.addElement(c.getCourseCode() + "  "
                        + c.getCourseName() + "  [" + c.getDepartment() + "]  "
                        + c.getCredits() + " cr");

            lblTotalHours.setText(String.valueOf(t.getTotalWeeklyHours()));
            lblAvgCredit.setText(String.format("%.2f", t.getAverageCourseCredit()));

            refreshAvailableCourses();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading teacher: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAvailableCourses() {
        try {
            availableModel.clear();
            Teacher t = getSelectedTeacher();
            String filterDept  = (String) cmbFilterDept.getSelectedItem();
            boolean compatOnly = chkCompatible.isSelected();

            for (Course c : ds.getCourses()) {
                if (c.isAssigned()) continue;
                if (!"All".equals(filterDept)
                        && !c.getDepartment().equals(filterDept)) continue;
                if (compatOnly && t != null
                        && !c.getDepartment().equals(t.getDepartment())) continue;
                availableModel.addElement(c.getCourseCode() + "  "
                        + c.getCourseName() + "  [" + c.getDepartment() + "]  "
                        + c.getCredits() + "cr  " + c.getWeeklyHours() + "h/wk");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading courses: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAssignmentTable() {
        try {
            assignTableModel.setRowCount(0);
            for (Assignment a : ds.getAssignments()) {
                Teacher t = ds.getTeacherById(a.getTeacherId());
                Course  c = ds.getCourseByCode(a.getCourseCode());
                assignTableModel.addRow(new Object[]{
                        a.getAssignmentId(),
                        t != null ? t.getFullName()   : a.getTeacherId(),
                        c != null ? c.getCourseName() : a.getCourseCode(),
                        a.getAssignedDate(), a.getStatus(), a.getNotes()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading assignments: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Assign / Unassign ──────────────────────────────────────

    private void doAssign() {
        try {
            Teacher t = getSelectedTeacher();
            if (t == null) {
                JOptionPane.showMessageDialog(this, "Please select a teacher.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String sel = listAvailable.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select an unassigned course from the left list.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String code = sel.split("\\s+")[0];
            Course c = ds.getCourseByCode(code);
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Course not found.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // RULE 5: Department mismatch warning (soft)
            if (!c.getDepartment().equals(t.getDepartment())) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Department Mismatch!\n"
                                + "Teacher: " + t.getDepartment() + "\n"
                                + "Course:  " + c.getDepartment() + "\n\n"
                                + "Proceed anyway?",
                        "Warning", JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) return;
            }

            String notes = txtNotes.getText().trim();
            if (notes.isEmpty()) notes = "Assigned via Assignment screen";

            String result = ds.assignCourse(t, c, notes);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(this,
                        "Course assigned! ID: " + result.split(":")[1],
                        "Assigned", JOptionPane.INFORMATION_MESSAGE);
                txtNotes.setText("");
                onTeacherSelected();
                loadAssignmentTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        result.replace("ERROR: ", ""),
                        "Assignment Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Unexpected error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUnassign() {
        try {
            Teacher t = getSelectedTeacher();
            if (t == null) {
                JOptionPane.showMessageDialog(this, "Please select a teacher.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String sel = listTeacherCourses.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a course from the right list to unassign.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String code = sel.split("\\s+")[0];
            Course c = ds.getCourseByCode(code);
            String cName = (c != null) ? c.getCourseName() : code;

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Unassign '" + cName + "' from " + t.getFullName() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            if (ds.unassignCourse(code)) {
                JOptionPane.showMessageDialog(this,
                        "Course unassigned successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                onTeacherSelected();
                refreshAvailableCourses();
                loadAssignmentTable();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to unassign course.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error unassigning course: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Report ─────────────────────────────────────────────────
    private void showReport() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("=== COURSE ASSIGNMENT REPORT ===\n\n");
            int totalAssigned = 0;
            double sumHours   = 0;

            for (Teacher t : ds.getTeachers()) {
                sb.append(t.getTitle()).append(" ").append(t.getFullName())
                        .append(" [").append(t.getTeacherId()).append("]\n");
                sb.append("  Dept: ").append(t.getDepartment()).append("\n");
                sb.append("  Load: ").append(t.getAssignedCourses().size())
                        .append("/").append(t.getMaxCourseLoad()).append("\n");
                sb.append("  Total hrs/wk: ").append(t.getTotalWeeklyHours()).append("\n");
                sb.append("  Avg credit:   ")
                        .append(String.format("%.2f", t.getAverageCourseCredit())).append("\n");
                sb.append("  Courses:\n");
                for (Course c : t.getAssignedCourses()) {
                    sb.append("    - ").append(c.getCourseCode())
                            .append(": ").append(c.getCourseName())
                            .append("  (").append(c.getCredits()).append(" cr, ")
                            .append(c.getWeeklyHours()).append("h/wk)\n");
                    totalAssigned++;
                    sumHours += c.getWeeklyHours();
                }
                sb.append("\n");
            }

            sb.append("─────────────────────────────\n");
            sb.append("Total assigned   : ").append(totalAssigned).append("\n");
            sb.append("Total unassigned : ")
                    .append(ds.getTotalUnassignedCourses()).append("\n");
            sb.append("Avg courses/teacher: ")
                    .append(String.format("%.2f",
                            ds.getAverageCoursesPerTeacher())).append("\n");
            sb.append("Avg credit (all) : ")
                    .append(String.format("%.2f",
                            ds.getAverageCourseCredit())).append("\n");
            sb.append("Total hrs/wk     : ").append((int) sumHours).append("\n");

            JTextArea area = new JTextArea(sb.toString(), 28, 60);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Assignment Report", JOptionPane.PLAIN_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error generating report: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Helpers ────────────────────────────────────────────────
    private Teacher getSelectedTeacher() {
        int idx = cmbTeacher.getSelectedIndex();
        if (idx < 0) return null;
        ArrayList<Teacher> list = ds.getTeachers();
        if (idx >= list.size()) return null;
        return list.get(idx);
    }

    private void clearTeacherInfo() {
        lblTeacherInfo.setText(" ");
        lblCurrentLoad.setText(" ");
        lblLoadBar.setText(" ");
        lblTotalHours.setText("0");
        lblAvgCredit.setText("0.00");
        teacherCoursesModel.clear();
    }

    private void goBack() {
        parent.refreshDashboard();
        parent.setVisible(true);
        dispose();
    }
}
