package view;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import dao.StudentDAO;
import dao.SubjectDAO;
import model.Student;
import model.Subject;
import model.Teacher;
import util.DBConnection;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginFrame() {
        setTitle("Login - School Management System");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        
        initComponents();
    }
    
    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel title = new JLabel("School Management System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(59, 130, 246));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(title, gbc);
        
        // Subtitle
        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        add(subtitle, gbc);
        
        // Username
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(userLabel, gbc);
        
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(passLabel, gbc);
        
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        add(passwordField, gbc);
        
        // Role
        gbc.gridx = 0;
        gbc.gridy = 4;
        
        // Login Button
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBackground(new Color(59, 130, 246));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        loginBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                loginBtn.setBackground(new Color(37, 99, 235));
            }
            
            @Override
            public void mouseExited(MouseEvent evt) {
                loginBtn.setBackground(new Color(59, 130, 246));
            }
            
            @Override
            public void mousePressed(MouseEvent evt) {
                loginBtn.setBackground(new Color(29, 78, 216));
            }
            
            @Override
            public void mouseReleased(MouseEvent evt) {
                loginBtn.setBackground(new Color(37, 99, 235));
            }
        });
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        add(loginBtn, gbc);
        
        // Login action
        loginBtn.addActionListener(e -> handleLogin());
        
        // Also allow Enter key to login
        passwordField.addActionListener(e -> handleLogin());
        
        // Add version info
        JLabel versionLabel = new JLabel("v1.0.0");
        versionLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(148, 163, 184));
        versionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 6;
        gbc.insets = new Insets(20, 10, 5, 10);
        add(versionLabel, gbc);
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter username and password!", 
                "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT user_id, username, password, role, full_name " +
                         "FROM users WHERE username = ? AND password = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String dbRole = rs.getString("role");
                int userId = rs.getInt("user_id");
                String fullName = rs.getString("full_name");
                
                dispose();
                
                // Load data from database
                StudentDAO studentDAO = new StudentDAO();
                SubjectDAO subjectDAO = new SubjectDAO();
                
                List<Student> students = studentDAO.getAllStudents();
                List<Subject> subjects = subjectDAO.getAllSubjects();
                
                // Convert to ArrayList
                ArrayList<Student> studentList = new ArrayList<>(students);
                ArrayList<Subject> subjectList = new ArrayList<>(subjects);
                
                if ("admin".equalsIgnoreCase(dbRole)) {
                    ArrayList<Teacher> teachers = new ArrayList<>();
                    // Add sample teachers for now
                    teachers.add(new Teacher(1, "Dr. Smith", "Mathematics", "smith@school.edu", "555-1001"));
                    teachers.add(new Teacher(2, "Prof. Johnson", "Science", "johnson@school.edu", "555-1002"));
                    teachers.add(new Teacher(3, "Ms. Williams", "English", "williams@school.edu", "555-1003"));
                    
                    AdminDashboard adminDash = new AdminDashboard(studentList, subjectList, teachers);
                    adminDash.setVisible(true);
                    
                } else if ("teacher".equalsIgnoreCase(dbRole)) {
                    TeacherDashboard teacherDash = new TeacherDashboard(studentList, subjectList);
                    teacherDash.setVisible(true);
                    
                } else if ("student".equalsIgnoreCase(dbRole)) {
                    JOptionPane.showMessageDialog(null,
                        "Student dashboard coming soon!\n" +
                        "You can view your grades through your teacher.",
                        "Information", JOptionPane.INFORMATION_MESSAGE);
                }
                
            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password!\n" +
                    "Please check your credentials and try again.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Database connection error!\n" +
                "Please make sure the database server is running.\n" +
                "Error: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Application error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Main method for testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}