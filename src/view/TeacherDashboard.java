package view;

import java.awt.BorderLayout;
import java.awt.Color;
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

public class TeacherDashboard extends JFrame implements SideBarPanel.PanelSwitcher {
    private GradePanel gradePanel;
    private ArrayList<Student> students;
    private ArrayList<Subject> subjects;
    
    public TeacherDashboard(ArrayList<Student> students, ArrayList<Subject> subjects) {
        this.students = students;
        this.subjects = subjects;
        
        setTitle("Teacher Dashboard - Grade Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        initComponents();
    }
    
    private void initComponents() {
        // Header with logout
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(16, 185, 129)); // Green for teacher
        header.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel title = new JLabel("Teacher Dashboard - Grade Management");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        
        JLabel subtitle = new JLabel("You can only view and manage grades");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(255, 255, 255, 200));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(16, 185, 129));
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());
        
        // Add hover effect to logout button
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
        
        header.add(titlePanel, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        
        // Only show grade panel for teachers
        gradePanel = new GradePanel(students, subjects);
        add(gradePanel, BorderLayout.CENTER);
        
        // Optional: Add teacher welcome message
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBackground(new Color(248, 250, 252));
        welcomePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        welcomePanel.setLayout(new BorderLayout());
        
        JLabel welcome = new JLabel("Welcome, Teacher!");
        welcome.setFont(new Font("Arial", Font.BOLD, 16));
        welcome.setForeground(new Color(30, 41, 59));
        
        JLabel instruction = new JLabel("Use the form below to add grades. You can view all grades in the table.");
        instruction.setFont(new Font("Arial", Font.PLAIN, 14));
        instruction.setForeground(new Color(100, 116, 139));
        
        welcomePanel.add(welcome, BorderLayout.NORTH);
        welcomePanel.add(instruction, BorderLayout.SOUTH);
        
        add(welcomePanel, BorderLayout.NORTH);
    }
    
    // Implement PanelSwitcher interface (though teacher only has one panel)
    @Override
    public void showGradePanel() {
        // Already showing grade panel
        // No action needed since teacher only sees grades
    }
    
    @Override
    public void showStudentPanel() {
        JOptionPane.showMessageDialog(this, 
            "Teachers can only access the Grade Panel.", 
            "Access Denied", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    @Override  
    public void showSubjectPanel() {
        JOptionPane.showMessageDialog(this, 
            "Teachers can only access the Grade Panel.", 
            "Access Denied", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    // ADD THIS METHOD to fix the error
    @Override
    public void showTeachersPanel() {
        JOptionPane.showMessageDialog(this, 
            "Teachers can only access the Grade Panel.", 
            "Access Denied", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", "Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            // Return to login screen
            new LoginFrame().setVisible(true);
        }
    }
}