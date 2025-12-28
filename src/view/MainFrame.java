package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JOptionPane;

import model.Student;
import model.Subject;

public class MainFrame extends JFrame implements SideBarPanel.PanelSwitcher {

    private JPanel contentPanel;
    private SideBarPanel sidebarPanel;

    // Panels
    private GradePanel gradePanel;
    private StudentsPanel studentPanel;
    private SubjectPanel subjectPanel;

    private ArrayList<Student> students;
    private ArrayList<Subject> subjects;

    public MainFrame(ArrayList<Student> students, ArrayList<Subject> subjects) {
        this.students = students;
        this.subjects = subjects;

        setTitle("Student Management System");
        
        // Set default size (will be overridden by maximized state)
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Start maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Enable window resizing
        setResizable(true);
        
        setLayout(new BorderLayout());

        // Initialize content panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setPreferredSize(new Dimension(1200, 700));

        // Initialize ALL panels with proper data
        gradePanel = new GradePanel(students, subjects);
        studentPanel = new StudentsPanel(students);
        subjectPanel = new SubjectPanel(subjects);

        // Make panels responsive
        makePanelsResponsive();

        // Start with studentPanel
        contentPanel.add(studentPanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        // Initialize sidebar - pass 'this' which implements PanelSwitcher
        sidebarPanel = new SideBarPanel(this);
        add(sidebarPanel, BorderLayout.WEST);
        
        // Add window listener for responsiveness
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updatePanelLayouts();
            }
        });
    }

    private void makePanelsResponsive() {
        // Set preferred sizes for panels
        gradePanel.setPreferredSize(new Dimension(1200, 700));
        studentPanel.setPreferredSize(new Dimension(1200, 700));
        subjectPanel.setPreferredSize(new Dimension(1200, 700));
    }

    private void updatePanelLayouts() {
        // This method can be called when window is resized
        // to adjust layouts dynamically
        revalidate();
        repaint();
    }

    // ---------------- Implement PanelSwitcher interface ----------------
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

    // ADD THIS METHOD to fix the error
    @Override
    public void showTeachersPanel() {
        JOptionPane.showMessageDialog(this, 
            "Teacher management is only available in Admin Dashboard.", 
            "Feature Not Available", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------------- Helper method ----------------
    private void switchPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}