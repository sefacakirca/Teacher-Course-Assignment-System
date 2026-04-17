package com.example.sinavsorulari;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();

    private JLabel lblTotalTeachers;
    private JLabel lblTotalCourses;
    private JLabel lblAssigned;
    private JLabel lblUnassigned;
    private JLabel lblAvgCourses;
    private JLabel lblAvgCredit;

    private JList<String>            listRecent;
    private DefaultListModel<String> listModel;

    private JButton btnTeachers;
    private JButton btnCourses;
    private JButton btnAssignment;
    private JButton btnLogout;
    private JButton btnRefresh;

    public MainFrame() {
        setTitle("Teacher Course Assignment System – Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 620);
        setLocationRelativeTo(null);
        initComponents();
        refreshDashboard();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildSideNav(), BorderLayout.WEST);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(30, 60, 114));
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("Teacher Course Assignment System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(Color.WHITE);

        User u = ds.getLoggedInUser();
        String info = (u != null)
                ? "Logged in: " + u.getFullName() + "  |  User: " + u.getUsername()
                : "Not logged in";
        JLabel userLbl = new JLabel(info);
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLbl.setForeground(new Color(180, 210, 255));

        bar.add(title,   BorderLayout.WEST);
        bar.add(userLbl, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildSideNav() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(new Color(22, 45, 90));
        nav.setBorder(new EmptyBorder(20, 10, 20, 10));
        nav.setPreferredSize(new Dimension(170, 0));

        JLabel navTitle = new JLabel("MENU");
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        navTitle.setForeground(new Color(130, 160, 210));
        navTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnTeachers   = navBtn("  Teachers");
        btnCourses    = navBtn("  Courses");
        btnAssignment = navBtn("  Assignments");
        btnRefresh    = navBtn("  Refresh");
        btnLogout     = navBtn("  Logout");

        nav.add(navTitle);
        nav.add(Box.createVerticalStrut(16));
        nav.add(btnTeachers);
        nav.add(Box.createVerticalStrut(8));
        nav.add(btnCourses);
        nav.add(Box.createVerticalStrut(8));
        nav.add(btnAssignment);
        nav.add(Box.createVerticalStrut(30));
        nav.add(btnRefresh);
        nav.add(Box.createVerticalGlue());
        nav.add(btnLogout);

        btnTeachers.addActionListener(e -> {
            new TeacherFrame(this).setVisible(true);
            setVisible(false);
        });
        btnCourses.addActionListener(e -> {
            new CourseFrame(this).setVisible(true);
            setVisible(false);
        });
        btnAssignment.addActionListener(e -> {
            new AssignmentFrame(this).setVisible(true);
            setVisible(false);
        });
        btnRefresh.addActionListener(e -> refreshDashboard());
        btnLogout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Logout",
                    JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                ds.setLoggedInUser(null);
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        return nav;
    }

    private JButton navBtn(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(150, 38));
        b.setPreferredSize(new Dimension(150, 38));
        b.setBackground(new Color(40, 80, 160));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(14, 14, 6, 14));
        p.setBackground(new Color(245, 247, 252));
        p.add(buildStatsPanel(), BorderLayout.NORTH);
        p.add(buildListPanel(),  BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new GridLayout(2, 3, 10, 10));
        p.setOpaque(false);

        lblTotalTeachers = new JLabel("0", SwingConstants.CENTER);
        lblTotalCourses  = new JLabel("0", SwingConstants.CENTER);
        lblAssigned      = new JLabel("0", SwingConstants.CENTER);
        lblUnassigned    = new JLabel("0", SwingConstants.CENTER);
        lblAvgCourses    = new JLabel("0.00", SwingConstants.CENTER);
        lblAvgCredit     = new JLabel("0.00", SwingConstants.CENTER);

        p.add(card(lblTotalTeachers, "Total Teachers",       new Color(52, 100, 200)));
        p.add(card(lblTotalCourses,  "Total Courses",        new Color(60, 160, 90)));
        p.add(card(lblAssigned,      "Assigned Courses",     new Color(200, 120, 30)));
        p.add(card(lblUnassigned,    "Unassigned Courses",   new Color(180, 50, 50)));
        p.add(card(lblAvgCourses,    "Avg Courses/Teacher",  new Color(100, 60, 180)));
        p.add(card(lblAvgCredit,     "Avg Course Credit",    new Color(40, 150, 160)));
        return p;
    }

    private JPanel card(JLabel valueLabel, String title, Color bg) {
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);

        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(new Color(220, 230, 255));

        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(bg);
        c.setBorder(new EmptyBorder(12, 10, 12, 10));
        c.add(valueLabel, BorderLayout.CENTER);
        c.add(lbl,        BorderLayout.SOUTH);
        return c;
    }

    private JPanel buildListPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JLabel lbl = new JLabel("Recent Assignments");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setBorder(new EmptyBorder(10, 0, 6, 0));
        p.add(lbl, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        listRecent = new JList<>(listModel);
        listRecent.setFont(new Font("Monospaced", Font.PLAIN, 12));
        listRecent.setFixedCellHeight(24);

        p.add(new JScrollPane(listRecent), BorderLayout.CENTER);
        return p;
    }

    public void refreshDashboard() {
        try {
            lblTotalTeachers.setText(String.valueOf(ds.getTeachers().size()));
            lblTotalCourses.setText(String.valueOf(ds.getCourses().size()));
            lblAssigned.setText(String.valueOf(ds.getTotalAssignedCourses()));
            lblUnassigned.setText(String.valueOf(ds.getTotalUnassignedCourses()));
            lblAvgCourses.setText(String.format("%.2f", ds.getAverageCoursesPerTeacher()));
            lblAvgCredit.setText(String.format("%.2f", ds.getAverageCourseCredit()));

            listModel.clear();
            ArrayList<Assignment> asgns = ds.getAssignments();
            for (int i = asgns.size() - 1; i >= Math.max(0, asgns.size() - 15); i--) {
                Assignment a = asgns.get(i);
                Teacher t = ds.getTeacherById(a.getTeacherId());
                Course  c = ds.getCourseByCode(a.getCourseCode());
                String tName = (t != null) ? t.getFullName()   : a.getTeacherId();
                String cName = (c != null) ? c.getCourseName() : a.getCourseCode();
                listModel.addElement(String.format("%-12s  %-22s  ->  %-26s  [%s]  %s",
                        a.getAssignmentId(), tName, cName,
                        a.getStatus(), a.getAssignedDate()));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error refreshing dashboard: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
