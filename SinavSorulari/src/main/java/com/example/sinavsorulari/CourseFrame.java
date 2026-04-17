package com.example.sinavsorulari;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
public class CourseFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();
    private MainFrame parent;

    private JTable courseTable;
    private DefaultTableModel tableModel;

    private JTextField    txtCode;
    private JTextField    txtName;
    private JTextField    txtCredits;
    private JTextField    txtWeeklyHours;
    private JComboBox<String> cmbDepartment;
    private JComboBox<String> cmbSemester;
    private JComboBox<String> cmbType;

    private JLabel lblTotalCredits;
    private JLabel lblAvgHours;

    private static final String[] DEPARTMENTS = {
            "Computer Science","Mathematics","Physics","Chemistry",
            "Biology","Engineering","Literature","History"
    };
    private static final String[] SEMESTERS = {
            "2024-2025 Spring","2024-2025 Fall",
            "2025-2026 Spring","2025-2026 Fall"
    };
    private static final String[] TYPES = {"Compulsory","Elective"};

    public CourseFrame(MainFrame parent) {
        this.parent = parent;
        setTitle("Course Management");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1040, 650);
        setLocationRelativeTo(null);
        initComponents();
        loadTable();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { goBack(); }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        add(buildTopBar(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildTablePanel(), buildFormPanel());
        split.setDividerLocation(560);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(40, 100, 60));
        bar.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel lbl = new JLabel("  Course Management");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);

        JButton back = new JButton("Back to Dashboard");
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(20, 70, 30));
        back.setFocusPainted(false);
        back.addActionListener(e -> goBack());

        User u = ds.getLoggedInUser();
        JLabel ul = new JLabel(u != null ? "User: " + u.getUsername() : "");
        ul.setForeground(new Color(180, 240, 200));
        ul.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        bar.add(lbl,  BorderLayout.WEST);
        bar.add(ul,   BorderLayout.CENTER);
        bar.add(back, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new EmptyBorder(10, 10, 4, 4));

        JLabel lbl = new JLabel("All Courses");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Code","Course Name","Department",
                "Credits","Hrs/Wk","Semester","Type","Assigned"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) {
                return c == 7 ? Boolean.class : String.class;
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.setRowHeight(24);
        courseTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        int[] widths = {65,180,130,55,55,120,80,60};
        for (int i = 0; i < widths.length; i++)
            courseTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Green highlight for assigned courses
        courseTable.setDefaultRenderer(Object.class,
                new DefaultTableCellRenderer() {
                    public Component getTableCellRendererComponent(JTable t, Object v,
                                                                   boolean sel, boolean foc, int row, int col) {
                        Component c = super.getTableCellRendererComponent(
                                t, v, sel, foc, row, col);
                        Object assigned = tableModel.getValueAt(row, 7);
                        if (!sel && Boolean.TRUE.equals(assigned))
                            c.setBackground(new Color(220, 240, 220));
                        else if (!sel)
                            c.setBackground(Color.WHITE);
                        return c;
                    }
                });

        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        p.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        // Stats bar (mathematical operations)
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        statsBar.setBackground(new Color(235, 248, 238));
        statsBar.add(new JLabel("Total Credits (all):"));
        lblTotalCredits = new JLabel("0");
        lblTotalCredits.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statsBar.add(lblTotalCredits);
        statsBar.add(new JLabel("  |  Avg Hrs/Week:"));
        lblAvgHours = new JLabel("0.00");
        lblAvgHours.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statsBar.add(lblAvgHours);
        p.add(statsBar, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout(4, 4));
        outer.setBorder(new EmptyBorder(10, 4, 4, 10));

        JLabel lbl = new JLabel("Course Details");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        outer.add(lbl, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Course Information"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 6, 5, 6);
        g.weightx = 1.0;

        int row = 0;
        row = addRow(form, g, row, "Course Code:",  txtCode = new JTextField(10));
        row = addRow(form, g, row, "Course Name:",  txtName = new JTextField(20));
        row = addRow(form, g, row, "Credits:",      txtCredits = new JTextField(5));
        row = addRow(form, g, row, "Weekly Hours:", txtWeeklyHours = new JTextField(5));

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Department:"), g);
        g.gridx = 1; cmbDepartment = new JComboBox<>(DEPARTMENTS);
        form.add(cmbDepartment, g); row++;

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Semester:"), g);
        g.gridx = 1; cmbSemester = new JComboBox<>(SEMESTERS);
        form.add(cmbSemester, g); row++;

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Course Type:"), g);
        g.gridx = 1; cmbType = new JComboBox<>(TYPES);
        form.add(cmbType, g); row++;

        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        JLabel note = new JLabel(
                "<html><i>Green rows = already assigned.</i></html>");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        note.setForeground(new Color(40, 120, 40));
        form.add(note, g);

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }

    private int addRow(JPanel p, GridBagConstraints g,
                       int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        p.add(new JLabel(label), g);
        g.gridx = 1; p.add(field, g);
        return row + 1;
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bar.setBackground(new Color(235, 248, 238));

        JButton btnAdd    = btn("Add",    new Color(40, 130, 60));
        JButton btnUpdate = btn("Update", new Color(30, 80, 180));
        JButton btnDelete = btn("Delete", new Color(190, 40, 40));
        JButton btnClear  = btn("Clear",  new Color(90, 90, 90));
        JButton btnFilter = btn("Filter by Dept", new Color(80, 50, 160));

        bar.add(btnAdd); bar.add(btnUpdate); bar.add(btnDelete);
        bar.add(btnClear); bar.add(btnFilter);

        btnAdd.addActionListener(e    -> addCourse());
        btnUpdate.addActionListener(e -> updateCourse());
        btnDelete.addActionListener(e -> deleteCourse());
        btnClear.addActionListener(e  -> clearForm());
        btnFilter.addActionListener(e -> filterByDepartment());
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

    public void loadTable() {
        tableModel.setRowCount(0);
        int totalCredits = 0, totalHours = 0;
        for (Course c : ds.getCourses()) {
            tableModel.addRow(new Object[]{
                    c.getCourseCode(), c.getCourseName(), c.getDepartment(),
                    c.getCredits(), c.getWeeklyHours(), c.getSemester(),
                    c.getCourseType(), c.isAssigned()
            });
            totalCredits += c.getCredits();
            totalHours   += c.getWeeklyHours();
        }
        int count = ds.getCourses().size();
        lblTotalCredits.setText(String.valueOf(totalCredits));
        lblAvgHours.setText(count > 0
                ? String.format("%.2f", (double) totalHours / count) : "0.00");
    }

    private void populateForm() {
        int row = courseTable.getSelectedRow();
        if (row < 0) return;
        String code = (String) tableModel.getValueAt(row, 0);
        Course c = ds.getCourseByCode(code);
        if (c == null) return;

        txtCode.setText(c.getCourseCode());
        txtName.setText(c.getCourseName());
        txtCredits.setText(String.valueOf(c.getCredits()));
        txtWeeklyHours.setText(String.valueOf(c.getWeeklyHours()));
        cmbDepartment.setSelectedItem(c.getDepartment());
        cmbSemester.setSelectedItem(c.getSemester());
        cmbType.setSelectedItem(c.getCourseType());
    }

    private void addCourse() {
        try {
            String code = txtCode.getText().trim().toUpperCase();
            String name = txtName.getText().trim();
            String cs   = txtCredits.getText().trim();
            String hs   = txtWeeklyHours.getText().trim();

            if (code.isEmpty() || name.isEmpty() || cs.isEmpty() || hs.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int credits = Integer.parseInt(cs);
            int hours   = Integer.parseInt(hs);

            if (credits < 1 || credits > 10) {
                JOptionPane.showMessageDialog(this,
                        "Credits must be between 1 and 10.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (hours < 1 || hours > 20) {
                JOptionPane.showMessageDialog(this,
                        "Weekly hours must be between 1 and 20.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Course c = new Course(code, name,
                    (String) cmbDepartment.getSelectedItem(),
                    credits, hours,
                    (String) cmbSemester.getSelectedItem(),
                    (String) cmbType.getSelectedItem());

            if (!ds.addCourse(c)) {
                JOptionPane.showMessageDialog(this,
                        "Course code '" + code + "' already exists.",
                        "Duplicate", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Credits and weekly hours must be valid numbers.",
                    "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error adding course: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCourse() {
        try {
            int row = courseTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Please select a course to update.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String code = (String) tableModel.getValueAt(row, 0);
            Course c = ds.getCourseByCode(code);
            if (c == null) return;

            String name = txtName.getText().trim();
            String cs   = txtCredits.getText().trim();
            String hs   = txtWeeklyHours.getText().trim();

            if (name.isEmpty() || cs.isEmpty() || hs.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Name, credits, and hours are required.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int credits = Integer.parseInt(cs);
            int hours   = Integer.parseInt(hs);

            c.setCourseName(name);
            c.setCredits(credits);
            c.setWeeklyHours(hours);
            c.setDepartment((String) cmbDepartment.getSelectedItem());
            c.setSemester((String) cmbSemester.getSelectedItem());
            c.setCourseType((String) cmbType.getSelectedItem());

            loadTable();
            JOptionPane.showMessageDialog(this, "Course updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Credits and hours must be valid numbers.",
                    "Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error updating course: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCourse() {
        try {
            int row = courseTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Please select a course to delete.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String code = (String) tableModel.getValueAt(row, 0);
            Course c = ds.getCourseByCode(code);
            if (c == null) return;

            String msg = "Delete course '" + c.getCourseName() + "'?";
            if (c.isAssigned())
                msg += "\n(Will also unassign from teacher.)";

            int confirm = JOptionPane.showConfirmDialog(this, msg,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            ds.deleteCourse(code);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course deleted.",
                    "Deleted", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error deleting course: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterByDepartment() {
        try {
            String dept = (String) JOptionPane.showInputDialog(this,
                    "Select department to filter:", "Filter by Department",
                    JOptionPane.QUESTION_MESSAGE, null, DEPARTMENTS, DEPARTMENTS[0]);
            if (dept == null) return;

            tableModel.setRowCount(0);
            int totalCredits = 0, totalHours = 0;
            for (Course c : ds.getCourses()) {
                if (c.getDepartment().equals(dept)) {
                    tableModel.addRow(new Object[]{
                            c.getCourseCode(), c.getCourseName(), c.getDepartment(),
                            c.getCredits(), c.getWeeklyHours(), c.getSemester(),
                            c.getCourseType(), c.isAssigned()
                    });
                    totalCredits += c.getCredits();
                    totalHours   += c.getWeeklyHours();
                }
            }
            int count = tableModel.getRowCount();
            lblTotalCredits.setText(String.valueOf(totalCredits));
            lblAvgHours.setText(count > 0
                    ? String.format("%.2f", (double) totalHours / count) : "0.00");

            if (count == 0) {
                JOptionPane.showMessageDialog(this,
                        "No courses found for: " + dept,
                        "Filter", JOptionPane.INFORMATION_MESSAGE);
                loadTable();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Filter error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtCode.setText(""); txtName.setText("");
        txtCredits.setText(""); txtWeeklyHours.setText("");
        cmbDepartment.setSelectedIndex(0);
        cmbSemester.setSelectedIndex(0);
        cmbType.setSelectedIndex(0);
        courseTable.clearSelection();
    }

    private void goBack() {
        parent.refreshDashboard();
        parent.setVisible(true);
        dispose();
    }
}
