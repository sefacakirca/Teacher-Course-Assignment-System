package com.example.sinavsorulari;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
public class TeacherFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();
    private MainFrame parent;

    private JTable teacherTable;
    private DefaultTableModel tableModel;

    private JTextField     txtTeacherId;
    private JTextField     txtFullName;
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JTextField     txtEmail;
    private JComboBox<String> cmbDepartment;
    private JComboBox<String> cmbTitle;
    private JSlider   sliderMaxLoad;
    private JLabel    lblMaxLoadValue;
    private JCheckBox chkActive;

    private JList<String>            listAssigned;
    private DefaultListModel<String> assignedModel;

    private JLabel lblTotalHours;
    private JLabel lblAvgCredit;

    private static final String[] DEPARTMENTS = {
            "Computer Science","Mathematics","Physics","Chemistry",
            "Biology","Engineering","Literature","History"
    };
    private static final String[] TITLES = {
            "Prof.","Assoc. Prof.","Asst. Prof.","Dr.","Lecturer","Instructor"
    };

    public TeacherFrame(MainFrame parent) {
        this.parent = parent;
        setTitle("Teacher Management");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        initComponents();
        loadTable();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { goBack(); }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        add(buildTopBar(),    BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildTablePanel(), buildFormPanel());
        split.setDividerLocation(540);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(30, 60, 114));
        bar.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel lbl = new JLabel("  Teacher Management");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);

        JButton back = new JButton("Back to Dashboard");
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(20, 40, 80));
        back.setFocusPainted(false);
        back.addActionListener(e -> goBack());

        User u = ds.getLoggedInUser();
        JLabel ul = new JLabel(u != null ? "User: " + u.getUsername() : "");
        ul.setForeground(new Color(180, 210, 255));
        ul.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        bar.add(lbl, BorderLayout.WEST);
        bar.add(ul,  BorderLayout.CENTER);
        bar.add(back, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new EmptyBorder(10, 10, 4, 4));

        JLabel lbl = new JLabel("All Teachers");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(lbl, BorderLayout.NORTH);

        String[] cols = {"ID","Full Name","Title","Department","Load","Courses","Active"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Class<?> getColumnClass(int c) {
                return c == 6 ? Boolean.class : String.class;
            }
        };
        teacherTable = new JTable(tableModel);
        teacherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        teacherTable.setRowHeight(24);
        teacherTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        teacherTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        int[] widths = {55,150,90,130,45,55,50};
        for (int i = 0; i < widths.length; i++)
            teacherTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        teacherTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        p.add(new JScrollPane(teacherTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout(4, 4));
        outer.setBorder(new EmptyBorder(10, 4, 4, 10));

        JLabel lbl = new JLabel("Teacher Details");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        outer.add(lbl, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Teacher Information"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 6, 4, 6);
        g.weightx = 1.0;

        int row = 0;
        row = addRow(form, g, row, "Teacher ID:",  txtTeacherId = new JTextField(12));
        row = addRow(form, g, row, "Full Name:",   txtFullName  = new JTextField(12));
        row = addRow(form, g, row, "Username:",    txtUsername  = new JTextField(12));
        row = addRow(form, g, row, "Password:",    txtPassword  = new JPasswordField(12));
        row = addRow(form, g, row, "Email:",       txtEmail     = new JTextField(12));

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Department:"), g);
        g.gridx = 1; cmbDepartment = new JComboBox<>(DEPARTMENTS);
        form.add(cmbDepartment, g); row++;

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Title:"), g);
        g.gridx = 1; cmbTitle = new JComboBox<>(TITLES);
        form.add(cmbTitle, g); row++;

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Max Course Load:"), g);
        g.gridx = 1;
        JPanel sp = new JPanel(new BorderLayout(4, 0));
        sliderMaxLoad = new JSlider(1, 8, 3);
        sliderMaxLoad.setMajorTickSpacing(1);
        sliderMaxLoad.setPaintTicks(true);
        sliderMaxLoad.setPaintLabels(true);
        sliderMaxLoad.setSnapToTicks(true);
        lblMaxLoadValue = new JLabel("3");
        lblMaxLoadValue.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMaxLoadValue.setPreferredSize(new Dimension(24, 24));
        sliderMaxLoad.addChangeListener(e ->
                lblMaxLoadValue.setText(String.valueOf(sliderMaxLoad.getValue())));
        sp.add(sliderMaxLoad,   BorderLayout.CENTER);
        sp.add(lblMaxLoadValue, BorderLayout.EAST);
        form.add(sp, g); row++;

        g.gridx = 0; g.gridy = row; form.add(new JLabel("Active:"), g);
        g.gridx = 1; chkActive = new JCheckBox("Teacher is active", true);
        form.add(chkActive, g);

        outer.add(form, BorderLayout.CENTER);

        // Assigned courses JList
        JPanel listPanel = new JPanel(new BorderLayout(4, 4));
        listPanel.setBorder(new TitledBorder("Assigned Courses & Stats"));

        assignedModel = new DefaultListModel<>();
        listAssigned  = new JList<>(assignedModel);
        listAssigned.setFont(new Font("Monospaced", Font.PLAIN, 11));
        listAssigned.setFixedCellHeight(20);
        JScrollPane ls = new JScrollPane(listAssigned);
        ls.setPreferredSize(new Dimension(0, 120));

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        statsRow.add(new JLabel("Total hrs/week:"));
        lblTotalHours = new JLabel("0");
        lblTotalHours.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsRow.add(lblTotalHours);
        statsRow.add(new JLabel("  |  Avg credit:"));
        lblAvgCredit = new JLabel("0.00");
        lblAvgCredit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsRow.add(lblAvgCredit);

        listPanel.add(ls,       BorderLayout.CENTER);
        listPanel.add(statsRow, BorderLayout.SOUTH);

        JPanel south = new JPanel(new BorderLayout());
        south.add(listPanel, BorderLayout.CENTER);
        outer.add(south, BorderLayout.SOUTH);

        return outer;
    }

    private int addRow(JPanel p, GridBagConstraints g,
                       int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; p.add(new JLabel(label), g);
        g.gridx = 1; p.add(field, g);
        return row + 1;
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bar.setBackground(new Color(235, 240, 255));

        JButton btnAdd    = actionBtn("Add",    new Color(40, 130, 60));
        JButton btnUpdate = actionBtn("Update", new Color(30, 80, 180));
        JButton btnDelete = actionBtn("Delete", new Color(190, 40, 40));
        JButton btnClear  = actionBtn("Clear",  new Color(90, 90, 90));
        JButton btnSearch = actionBtn("Search", new Color(80, 50, 160));

        bar.add(btnAdd); bar.add(btnUpdate); bar.add(btnDelete);
        bar.add(btnClear); bar.add(btnSearch);

        btnAdd.addActionListener(e    -> addTeacher());
        btnUpdate.addActionListener(e -> updateTeacher());
        btnDelete.addActionListener(e -> deleteTeacher());
        btnClear.addActionListener(e  -> clearForm());
        btnSearch.addActionListener(e -> searchTeacher());
        return bar;
    }

    private JButton actionBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Teacher t : ds.getTeachers()) {
            tableModel.addRow(new Object[]{
                    t.getTeacherId(), t.getFullName(), t.getTitle(),
                    t.getDepartment(), t.getMaxCourseLoad(),
                    t.getAssignedCourses().size(), t.isActive()
            });
        }
    }

    private void populateForm() {
        int row = teacherTable.getSelectedRow();
        if (row < 0) return;
        String id = (String) tableModel.getValueAt(row, 0);
        Teacher t = ds.getTeacherById(id);
        if (t == null) return;

        txtTeacherId.setText(t.getTeacherId());
        txtFullName.setText(t.getFullName());
        txtUsername.setText(t.getUsername());
        txtPassword.setText(t.getPassword());
        txtEmail.setText(t.getEmail());
        cmbDepartment.setSelectedItem(t.getDepartment());
        cmbTitle.setSelectedItem(t.getTitle());
        sliderMaxLoad.setValue(t.getMaxCourseLoad());
        lblMaxLoadValue.setText(String.valueOf(t.getMaxCourseLoad()));
        chkActive.setSelected(t.isActive());

        assignedModel.clear();
        for (Course c : t.getAssignedCourses())
            assignedModel.addElement(c.getCourseCode() + "  " + c.getCourseName()
                    + "  (" + c.getCredits() + " cr, " + c.getWeeklyHours() + "h/wk)");

        lblTotalHours.setText(String.valueOf(t.getTotalWeeklyHours()));
        lblAvgCredit.setText(String.format("%.2f", t.getAverageCourseCredit()));
    }

    // ── CRUD ──────────────────────────────────────────────────
    private void addTeacher() {
        try {
            String id    = txtTeacherId.getText().trim();
            String name  = txtFullName.getText().trim();
            String user  = txtUsername.getText().trim();
            String pass  = new String(txtPassword.getPassword()).trim();
            String email = txtEmail.getText().trim();

            if (id.isEmpty() || name.isEmpty() || user.isEmpty()
                    || pass.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Invalid email address.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pass.length() < 4) {
                JOptionPane.showMessageDialog(this,
                        "Password must be at least 4 characters.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Teacher t = new Teacher(id, user, pass, name, email,
                    (String) cmbDepartment.getSelectedItem(),
                    (String) cmbTitle.getSelectedItem(),
                    sliderMaxLoad.getValue());
            t.setActive(chkActive.isSelected());

            if (!ds.addTeacher(t)) {
                JOptionPane.showMessageDialog(this,
                        "Teacher ID '" + id + "' already exists.",
                        "Duplicate", JOptionPane.ERROR_MESSAGE);
                return;
            }
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Teacher added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error adding teacher: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTeacher() {
        try {
            int row = teacherTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Please select a teacher to update.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            Teacher t = ds.getTeacherById(id);
            if (t == null) return;

            String name  = txtFullName.getText().trim();
            String email = txtEmail.getText().trim();
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Name and Email cannot be empty.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@")) {
                JOptionPane.showMessageDialog(this, "Invalid email address.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            t.setFullName(name);
            t.setEmail(email);
            t.setDepartment((String) cmbDepartment.getSelectedItem());
            t.setTitle((String) cmbTitle.getSelectedItem());
            t.setMaxCourseLoad(sliderMaxLoad.getValue());
            t.setActive(chkActive.isSelected());

            loadTable();
            JOptionPane.showMessageDialog(this, "Teacher updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error updating teacher: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTeacher() {
        try {
            int row = teacherTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                        "Please select a teacher to delete.",
                        "Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            Teacher t = ds.getTeacherById(id);
            if (t == null) return;

            String msg = "Delete teacher '" + t.getFullName() + "'?";
            if (!t.getAssignedCourses().isEmpty())
                msg += "\n(" + t.getAssignedCourses().size()
                        + " course(s) will be unassigned.)";

            int confirm = JOptionPane.showConfirmDialog(this, msg,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            ds.deleteTeacher(id);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Teacher deleted.",
                    "Deleted", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error deleting teacher: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchTeacher() {
        try {
            String query = JOptionPane.showInputDialog(this,
                    "Enter teacher name or ID:", "Search",
                    JOptionPane.QUESTION_MESSAGE);
            if (query == null || query.trim().isEmpty()) return;
            query = query.trim().toLowerCase();

            tableModel.setRowCount(0);
            for (Teacher t : ds.getTeachers()) {
                if (t.getFullName().toLowerCase().contains(query)
                        || t.getTeacherId().toLowerCase().contains(query)
                        || t.getDepartment().toLowerCase().contains(query)) {
                    tableModel.addRow(new Object[]{
                            t.getTeacherId(), t.getFullName(), t.getTitle(),
                            t.getDepartment(), t.getMaxCourseLoad(),
                            t.getAssignedCourses().size(), t.isActive()
                    });
                }
            }
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No teachers found for: " + query,
                        "Search", JOptionPane.INFORMATION_MESSAGE);
                loadTable();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Search error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtTeacherId.setText(""); txtFullName.setText("");
        txtUsername.setText(""); txtPassword.setText(""); txtEmail.setText("");
        cmbDepartment.setSelectedIndex(0); cmbTitle.setSelectedIndex(0);
        sliderMaxLoad.setValue(3); chkActive.setSelected(true);
        assignedModel.clear();
        lblTotalHours.setText("0"); lblAvgCredit.setText("0.00");
        teacherTable.clearSelection();
    }

    private void goBack() {
        parent.refreshDashboard();
        parent.setVisible(true);
        dispose();
    }
}
