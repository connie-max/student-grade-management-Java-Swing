package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import model.Student;
import model.Subject;
import model.Teacher;

public class AdminDashboard extends JFrame implements SideBarPanel.PanelSwitcher {

    private JPanel contentPanel;
    private SideBarPanel sidebarPanel;

    // Panels
    private GradePanel gradePanel;
    private StudentsPanel studentPanel;
    private SubjectPanel subjectPanel;
    private TeachersPanel teachersPanel;

    private ArrayList<Student> students;
    private ArrayList<Subject> subjects;
    private ArrayList<Teacher> teachers;

    public AdminDashboard(ArrayList<Student> students, ArrayList<Subject> subjects, ArrayList<Teacher> teachers) {
        this.students = students;
        this.subjects = subjects;
        this.teachers = teachers;

        setTitle("Admin Dashboard - School Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
        setLayout(new BorderLayout());

        initComponents();
    }

    private void initComponents() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(59, 130, 246));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());

        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(220, 38, 38));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(239, 68, 68));
            }
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setPreferredSize(new Dimension(1200, 700));

        // Initialize panels - NOTE: TeachersPanel now has NO PARAMETER
        gradePanel = new GradePanel(students, subjects);
        studentPanel = new StudentsPanel(students);
        subjectPanel = new SubjectPanel(subjects);
        teachersPanel = new TeachersPanel(); // CHANGED: No parameter needed!

        gradePanel.setPreferredSize(new Dimension(1200, 700));
        studentPanel.setPreferredSize(new Dimension(1200, 700));
        subjectPanel.setPreferredSize(new Dimension(1200, 700));
        teachersPanel.setPreferredSize(new Dimension(1200, 700));

        contentPanel.add(studentPanel, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        sidebarPanel = new SideBarPanel(this);
        add(sidebarPanel, BorderLayout.WEST);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                revalidate();
                repaint();
            }
        });
    }

    @Override
    public void showGradePanel() {
        switchPanel(gradePanel);
    }

    @Override
    public void showStudentPanel() {
        switchPanel(studentPanel);
    }

    @Override
    public void showSubjectPanel() {
        switchPanel(subjectPanel);
    }

    @Override
    public void showTeachersPanel() {
        switchPanel(teachersPanel);
    }

    private void switchPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}