package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import dao.GradeDAO;
import dao.StudentDAO;
import dao.SubjectDAO;
import dao.TeacherDAO;
import model.Grade;
import model.Student;
import model.Subject;
import model.Teacher;

public class GradePanel extends JPanel {
    private JComboBox<Student> studentCombo;
    private JComboBox<Subject> subjectCombo;
    private JTextField gradeField;
    private JButton addButton, updateButton, cancelButton;
    private JLabel errorLabel;
    private JLabel statsLabel;

    private JTable gradeTable;
    private DefaultTableModel tableModel;

    private GradeDAO gradeDAO;
    private TeacherDAO teacherDAO;
    private StudentDAO studentDAO;
    private SubjectDAO subjectDAO;

    private ArrayList<Student> students;
    private ArrayList<Subject> allSubjects;
    private ArrayList<Subject> filteredSubjects;

    private Grade selectedGrade = null;

    private JPanel formPanel;
    private JScrollPane tableScrollPane;
    
    // Student selection panel
    private JPanel studentSelectionPanel;
    private JComboBox<Student> viewStudentCombo;
    private JButton loadGradesButton;
    private JButton viewAllButton;
    private JButton viewTopPerformersButton;
    private JLabel currentViewLabel;
    
    private int currentStudentId = 0;

    public GradePanel(ArrayList<Student> students, ArrayList<Subject> subjects) {
        this.students = students;
        this.allSubjects = subjects;
        this.filteredSubjects = new ArrayList<>();

        // Initialize DAOs
        this.gradeDAO = new GradeDAO();
        this.teacherDAO = new TeacherDAO();
        this.studentDAO = new StudentDAO();
        this.subjectDAO = new SubjectDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        initHeader();
        initStudentSelectionPanel();
        initForm();
        initTable();
        setupLayout();
        
        // Initial load from database
        refreshStudentsAndSubjectsFromDatabase();
        loadAllGrades();
        updateStats();
        
        // Add debug button for testing
        addDebugButton();
    }
    
    private void addDebugButton() {
        JButton debugBtn = new JButton("Debug Test");
        debugBtn.addActionListener(e -> testAddGrade());
        debugBtn.setVisible(false); // Set to true for debugging
        add(debugBtn, BorderLayout.SOUTH);
    }
    
    private void testAddGrade() {
        System.out.println("=== DEBUG: Testing Grade System ===");
        
        // Test 1: Check database connection
        System.out.println("1. Testing database connection...");
        boolean connOk = gradeDAO.testConnection();
        System.out.println("   Database connection: " + (connOk ? "✅ OK" : "❌ FAILED"));
        
        // Test 2: Check total grades
        int totalGrades = gradeDAO.getTotalGrades();
        System.out.println("2. Total grades in database: " + totalGrades);
        
        // Test 3: Try to add a test grade
        System.out.println("3. Attempting to add test grade...");
        Grade testGrade = new Grade();
        testGrade.setStudentId(61); // Joy Boy
        testGrade.setSubjectId(8);  // Mathematics
        testGrade.setGrade(95.0);
        
        boolean success = gradeDAO.addGrade(testGrade);
        System.out.println("   Add grade result: " + (success ? "✅ SUCCESS" : "❌ FAILED"));
        
        if (success) {
            System.out.println("   New grade ID: " + testGrade.getId());
            loadAllGrades(); // Refresh the table
        }
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("Grade Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("View and manage student grades. 🎓 Shows top performers!");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsLabel.setForeground(new Color(59, 130, 246));
        statsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(248, 250, 252));
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(statsLabel, BorderLayout.EAST);

        header.add(topPanel, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
    }

    private void initStudentSelectionPanel() {
        studentSelectionPanel = new JPanel(new BorderLayout(10, 0));
        studentSelectionPanel.setBackground(new Color(248, 250, 252));
        studentSelectionPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setBackground(new Color(248, 250, 252));

        // Label
        JLabel selectLabel = new JLabel("View Grades For:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 14));
        selectLabel.setForeground(new Color(30, 41, 59));

        // Student ComboBox
        viewStudentCombo = new JComboBox<>();
        viewStudentCombo.addItem(createPlaceholderStudent());
        for (Student student : students) {
            viewStudentCombo.addItem(student);
        }
        styleComboBox(viewStudentCombo);
        viewStudentCombo.setPreferredSize(new Dimension(250, 35));

        // Load Grades Button
        loadGradesButton = new JButton("Load Student Grades");
        styleButton(loadGradesButton, new Color(59, 130, 246), Color.WHITE);

        // View All Button
        viewAllButton = new JButton("View All Grades");
        styleButton(viewAllButton, new Color(139, 92, 246), Color.WHITE);

        // Top Performers Button
        viewTopPerformersButton = new JButton("🏆 Top Performers");
        styleButton(viewTopPerformersButton, new Color(245, 158, 11), Color.WHITE);

        // Current View Label
        currentViewLabel = new JLabel("Currently viewing: All Grades");
        currentViewLabel.setFont(new Font("Arial", Font.BOLD, 13));
        currentViewLabel.setForeground(new Color(16, 185, 129));
        currentViewLabel.setBorder(new EmptyBorder(5, 0, 0, 0));

        controlPanel.add(selectLabel);
        controlPanel.add(viewStudentCombo);
        controlPanel.add(loadGradesButton);
        controlPanel.add(viewAllButton);
        controlPanel.add(viewTopPerformersButton);

        studentSelectionPanel.add(controlPanel, BorderLayout.NORTH);
        studentSelectionPanel.add(currentViewLabel, BorderLayout.SOUTH);

        // Add listeners
        loadGradesButton.addActionListener(e -> loadSelectedStudentGrades());
        viewAllButton.addActionListener(e -> loadAllGrades());
        viewTopPerformersButton.addActionListener(e -> showTopPerformers());
    }

    private Student createPlaceholderStudent() {
        Student placeholder = new Student();
        placeholder.setStudentId(0);
        placeholder.setName("-- Select Student --");
        return placeholder;
    }

    private void initForm() {
        formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Form title
        JLabel formTitle = new JLabel("Add/Edit Grade");
        formTitle.setFont(new Font("Arial", Font.BOLD, 18));
        formTitle.setForeground(new Color(30, 41, 59));

        JLabel formSubtitle = new JLabel("Select student, then subject to add or edit grade");
        formSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        formSubtitle.setForeground(new Color(100, 116, 139));
        formSubtitle.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Form content
        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Labels
        JLabel studentLabel = new JLabel("Student:");
        studentLabel.setFont(new Font("Arial", Font.BOLD, 14));
        studentLabel.setForeground(new Color(30, 41, 59));

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 14));
        subjectLabel.setForeground(new Color(30, 41, 59));

        JLabel gradeLabel = new JLabel("Grade (0-100):");
        gradeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gradeLabel.setForeground(new Color(30, 41, 59));

        // Student ComboBox
        studentCombo = new JComboBox<>();
        for (Student student : students) {
            studentCombo.addItem(student);
        }
        styleComboBox(studentCombo);
        studentCombo.addActionListener(e -> onStudentSelected());

        // Subject ComboBox
        subjectCombo = new JComboBox<>();
        styleComboBox(subjectCombo);
        subjectCombo.setEnabled(false);

        // Grade Field
        gradeField = new JTextField();
        gradeField.setFont(new Font("Arial", Font.PLAIN, 14));
        gradeField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        gradeField.setBackground(Color.WHITE);
        gradeField.setToolTipText("Enter grade from 0 to 100");

        // Layout - Row 1: Student
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        formContent.add(studentLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formContent.add(studentCombo, gbc);

        // Row 2: Subject
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        formContent.add(subjectLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formContent.add(subjectCombo, gbc);

        // Row 3: Grade
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.2;
        formContent.add(gradeLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formContent.add(gradeField, gbc);

        // Error Label
        errorLabel = new JLabel();
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(Color.RED);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formContent.add(errorLabel, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        addButton = new JButton("Add Grade");
        updateButton = new JButton("Update Grade");
        cancelButton = new JButton("Cancel");

        styleButton(addButton, new Color(59, 130, 246), Color.WHITE);
        styleButton(updateButton, new Color(16, 185, 129), Color.WHITE);
        styleButton(cancelButton, new Color(100, 116, 139), Color.WHITE);

        updateButton.setVisible(false);
        cancelButton.setVisible(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 4;
        formContent.add(buttonPanel, gbc);

        // Add all components to form panel
        JPanel formInner = new JPanel(new BorderLayout(10, 10));
        formInner.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(formTitle, BorderLayout.NORTH);
        titlePanel.add(formSubtitle, BorderLayout.SOUTH);

        formInner.add(titlePanel, BorderLayout.NORTH);
        formInner.add(formContent, BorderLayout.CENTER);

        formPanel.add(formInner, BorderLayout.CENTER);

        // Add listeners
        addButton.addActionListener(e -> handleAddGrade());
        updateButton.addActionListener(e -> handleUpdateGrade());
        cancelButton.addActionListener(e -> cancelEdit());
    }

    private void initTable() {
        String[] columns = { "Student Name", "Subject Name", "Subject Teacher", "Grade (0-100)", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        gradeTable = new JTable(tableModel);
        gradeTable.setRowHeight(40);
        gradeTable.setFont(new Font("Arial", Font.PLAIN, 13));
        gradeTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        gradeTable.getTableHeader().setBackground(new Color(241, 245, 249));
        gradeTable.getTableHeader().setForeground(new Color(30, 41, 59));
        gradeTable.setShowGrid(true);
        gradeTable.setGridColor(new Color(226, 232, 240));
        gradeTable.setIntercellSpacing(new Dimension(0, 0));

        // Set column widths
        gradeTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        gradeTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        gradeTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        gradeTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        gradeTable.getColumnModel().getColumn(4).setPreferredWidth(150);

        // Center align Grade column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        gradeTable.getColumnModel().getColumn(0).setCellRenderer(leftRenderer);
        gradeTable.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);
        gradeTable.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);
        gradeTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Custom renderers
        gradeTable.getColumnModel().getColumn(3).setCellRenderer(new GradeValueRenderer());
        gradeTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        gradeTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));

        tableScrollPane = new JScrollPane(gradeTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
    }

    private void setupLayout() {
        JPanel mainContent = new JPanel(new BorderLayout(0, 20));
        mainContent.setBackground(new Color(248, 250, 252));
        mainContent.setBorder(new EmptyBorder(0, 20, 20, 20));

        // Create a panel for the top section (student selection)
        JPanel topSection = new JPanel(new BorderLayout(0, 10));
        topSection.setBackground(new Color(248, 250, 252));
        topSection.add(studentSelectionPanel, BorderLayout.NORTH);
        topSection.add(formPanel, BorderLayout.CENTER);

        // Create a panel for the table section
        JPanel tableSection = new JPanel(new BorderLayout(10, 0));
        tableSection.setBackground(new Color(248, 250, 252));

        JLabel tableTitle = new JLabel("Grade Records");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(new Color(30, 41, 59));

        JLabel tableSubtitle = new JLabel("View and manage all grade records");
        tableSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        tableSubtitle.setForeground(new Color(100, 116, 139));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(248, 250, 252));
        titlePanel.add(tableTitle, BorderLayout.NORTH);
        titlePanel.add(tableSubtitle, BorderLayout.SOUTH);
        titlePanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        tableSection.add(titlePanel, BorderLayout.NORTH);
        tableSection.add(tableScrollPane, BorderLayout.CENTER);

        // Add everything to main content
        mainContent.add(topSection, BorderLayout.NORTH);
        mainContent.add(tableSection, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        combo.setBackground(Color.WHITE);
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setFocusPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    private void onStudentSelected() {
        Student selectedStudent = (Student) studentCombo.getSelectedItem();
        if (selectedStudent != null) {
            filterSubjectsForStudent(selectedStudent);
        }
    }
    
    private void filterSubjectsForStudent(Student student) {
        filteredSubjects.clear();
        subjectCombo.removeAllItems();
        
        if (student == null || student.getStudentId() == 0) {
            subjectCombo.setEnabled(false);
            return;
        }

        String studentProgramCode = getProgramCode(student.getProgramId());
        int yearLevel = student.getYearLevel();

        System.out.println("Filtering subjects for: " + student.getName() + 
                          " | Program: " + studentProgramCode + " | Year: " + yearLevel);
        
        // Filter subjects by student's program and year level
        for (Subject subject : allSubjects) {
            if (subject.getProgramCode().equals(studentProgramCode) && 
                subject.getYearLevel() == yearLevel) {
                filteredSubjects.add(subject);
                subjectCombo.addItem(subject);
            }
        }

        subjectCombo.setEnabled(!filteredSubjects.isEmpty());

        if (filteredSubjects.isEmpty()) {
            Subject placeholder = new Subject();
            placeholder.setSubjectId(0);
            placeholder.setName("No subjects available for " + studentProgramCode + " Year " + yearLevel);
            subjectCombo.addItem(placeholder);
            subjectCombo.setEnabled(false);
        }
    }
    
    private String getProgramCode(int programId) {
        switch (programId) {
            case 1:
                return "BSIT";
            case 2:
            case 5:
                return "BSBA";
            default:
                return "BSIT";
        }
    }

    // ============ DATABASE METHODS ============

    private void refreshStudentsAndSubjectsFromDatabase() {
        try {
            // Load fresh data from database
            List<Student> freshStudents = studentDAO.getAllStudents();
            List<Subject> freshSubjects = subjectDAO.getAllSubjects();
            
            // Update the ArrayLists
            students.clear();
            students.addAll(freshStudents);
            
            allSubjects.clear();
            allSubjects.addAll(freshSubjects);
            
            System.out.println("✓ Initial load: " + students.size() + " students, " + 
                             allSubjects.size() + " subjects");
            
        } catch (Exception e) {
            System.err.println("❌ ERROR in initial load: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadAllGrades() {
        try {
            System.out.println("Loading all grades from database...");
            List<Grade> allGrades = gradeDAO.getAllGrades();
            System.out.println("Found " + allGrades.size() + " grades in database");
            
            refreshTable(allGrades);
            currentViewLabel.setText("Currently viewing: All Grades");
            currentStudentId = 0;
            errorLabel.setText("✓ Loaded all grades from database");
            errorLabel.setForeground(new Color(34, 197, 94));
            updateStats();
        } catch (Exception e) {
            errorLabel.setText("Error loading grades: " + e.getMessage());
            System.err.println("❌ ERROR loading grades: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error loading grades: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSelectedStudentGrades() {
        Student selected = (Student) viewStudentCombo.getSelectedItem();
        if (selected == null || selected.getStudentId() == 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a student first!", 
                "No Student Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        loadGradesForStudent(selected.getStudentId());
    }
    
    private void loadGradesForStudent(int studentId) {
        try {
            System.out.println("Loading grades for student ID: " + studentId);
            Student student = studentDAO.getStudentById(studentId);
            if (student == null) {
                JOptionPane.showMessageDialog(this, 
                    "Student not found in database!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            List<Grade> studentGrades = gradeDAO.getGradesByStudent(studentId);
            System.out.println("Found " + studentGrades.size() + " grades for student: " + student.getName());
            
            refreshTable(studentGrades);
            
            currentViewLabel.setText("Currently viewing: " + student.getName() + "'s Grades");
            currentStudentId = studentId;
            errorLabel.setText("✓ Showing grades for: " + student.getName());
            errorLabel.setForeground(new Color(34, 197, 94));
            updateStats();
            
        } catch (Exception e) {
            errorLabel.setText("Error loading student grades: " + e.getMessage());
            System.err.println("❌ ERROR loading student grades: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error loading grades: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshTable(List<Grade> grades) {
        tableModel.setRowCount(0);
        
        if (grades.isEmpty()) {
            tableModel.addRow(new Object[] {
                "No grades found", 
                "", 
                "", 
                "", 
                ""
            });
            System.out.println("No grades to display in table");
            return;
        }
        
        System.out.println("Refreshing table with " + grades.size() + " grades");
        
        for (Grade grade : grades) {
            try {
                // Use helper methods from the new GradeDAO
                String studentName = gradeDAO.getStudentName(grade.getStudentId());
                String subjectName = gradeDAO.getSubjectName(grade.getSubjectId());
                
                Subject subject = subjectDAO.getSubjectById(grade.getSubjectId());
                String teacherName = "Not Assigned";
                
                if (subject != null && subject.getTeacherId() > 0) {
                    Teacher teacher = teacherDAO.getTeacherById(subject.getTeacherId());
                    teacherName = (teacher != null) ? teacher.getName() : "Unknown";
                }
                
                tableModel.addRow(new Object[] {
                    studentName,
                    subjectName,
                    teacherName,
                    String.format("%.1f", grade.getGrade()),
                    ""
                });
                
                System.out.println("Added to table: " + studentName + " - " + subjectName + " - " + grade.getGrade());
                
            } catch (Exception e) {
                System.err.println("❌ Error adding grade to table: " + e.getMessage());
            }
        }
        
        System.out.println("✓ Table refreshed with " + tableModel.getRowCount() + " rows");
    }

    private void handleAddGrade() {
        Student student = (Student) studentCombo.getSelectedItem();
        Subject subject = (Subject) subjectCombo.getSelectedItem();
        String gradeValueStr = gradeField.getText().trim();

        System.out.println("=== Attempting to add grade ===");
        System.out.println("Student: " + (student != null ? student.getName() : "null"));
        System.out.println("Subject: " + (subject != null ? subject.getName() : "null"));
        System.out.println("Grade value: " + gradeValueStr);

        if (student == null || subject == null || gradeValueStr.isEmpty()) {
            errorLabel.setText("Please select a student, subject, and enter a grade!");
            System.err.println("❌ Validation failed: Missing fields");
            return;
        }

        if (subject.getSubjectId() == 0) {
            errorLabel.setText("Please select a valid subject!");
            System.err.println("❌ Validation failed: Invalid subject");
            return;
        }

        double gradeValue;
        try {
            gradeValue = Double.parseDouble(gradeValueStr);
            System.out.println("Parsed grade value: " + gradeValue);
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid grade value! Please enter a number.");
            System.err.println("❌ Validation failed: Not a number");
            return;
        }

        if (gradeValue < 0 || gradeValue > 100) {
            errorLabel.setText("Grade must be between 0 - 100");
            System.err.println("❌ Validation failed: Grade out of range");
            return;
        }

        try {
            System.out.println("Checking if grade exists for student " + student.getStudentId() + 
                             " and subject " + subject.getSubjectId());
            
            if (gradeDAO.gradeExists(student.getStudentId(), subject.getSubjectId())) {
                errorLabel.setText("This student already has a grade for this subject!");
                System.err.println("❌ Validation failed: Duplicate grade");
                JOptionPane.showMessageDialog(this,
                        "Duplicate Grade Error!\n\n" +
                        "Student: " + student.getName() + "\n" +
                        "Subject: " + subject.getName() + "\n\n" +
                        "This student already has a grade for this subject.\n" +
                        "Please edit the existing grade instead.",
                        "Duplicate Grade",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Grade grade = new Grade();
            grade.setStudentId(student.getStudentId());
            grade.setSubjectId(subject.getSubjectId());
            grade.setGrade(gradeValue);

            System.out.println("Calling gradeDAO.addGrade()...");
            boolean success = gradeDAO.addGrade(grade);

            if (success) {
                String teacherName = getTeacherNameForSubject(subject);
                System.out.println("✅ Grade added successfully! New grade ID: " + grade.getId());
                
                JOptionPane.showMessageDialog(this,
                        "✅ Grade added successfully!\n\n" +
                                "Student: " + student.getName() + "\n" +
                                "Subject: " + subject.getName() + "\n" +
                                "Teacher: " + teacherName + "\n" +
                                "Grade: " + String.format("%.1f", gradeValue) + "/100\n\n" +
                                "The grade has been saved to the database.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                resetForm();
                
                if (currentStudentId > 0 && currentStudentId == student.getStudentId()) {
                    loadGradesForStudent(currentStudentId);
                } else {
                    loadAllGrades();
                }
                
                errorLabel.setText("✓ Grade added successfully!");
                errorLabel.setForeground(new Color(34, 197, 94));
            } else {
                errorLabel.setText("Failed to add grade to database!");
                System.err.println("❌ gradeDAO.addGrade() returned false");
            }
        } catch (Exception e) {
            errorLabel.setText("Database error: " + e.getMessage());
            System.err.println("❌ Exception in handleAddGrade: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error saving grade: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateGrade() {
        if (selectedGrade == null)
            return;

        String gradeValueStr = gradeField.getText().trim();
        if (gradeValueStr.isEmpty()) {
            errorLabel.setText("Please enter a grade!");
            return;
        }

        double gradeValue;
        try {
            gradeValue = Double.parseDouble(gradeValueStr);
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid grade value!");
            return;
        }

        if (gradeValue < 0 || gradeValue > 100) {
            errorLabel.setText("Grade must be between 0 - 100");
            return;
        }

        try {
            selectedGrade.setGrade(gradeValue);
            boolean success = gradeDAO.updateGrade(selectedGrade);

            if (success) {
                Student student = studentDAO.getStudentById(selectedGrade.getStudentId());
                Subject subject = subjectDAO.getSubjectById(selectedGrade.getSubjectId());
                String teacherName = getTeacherNameForSubject(subject);

                JOptionPane.showMessageDialog(this,
                        "✅ Grade updated successfully!\n\n" +
                                "Student: " + student.getName() + "\n" +
                                "Subject: " + subject.getName() + "\n" +
                                "Teacher: " + teacherName + "\n" +
                                "New Grade: " + String.format("%.1f", gradeValue) + "/100\n\n" +
                                "The grade has been updated in the database.",
                        "Update Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                resetForm();
                
                if (currentStudentId > 0 && currentStudentId == selectedGrade.getStudentId()) {
                    loadGradesForStudent(currentStudentId);
                } else {
                    loadAllGrades();
                }
                
                errorLabel.setText("✓ Grade updated successfully!");
                errorLabel.setForeground(new Color(34, 197, 94));
            } else {
                errorLabel.setText("Failed to update grade!");
            }
        } catch (Exception e) {
            errorLabel.setText("Database error: " + e.getMessage());
        }
    }

    private void cancelEdit() {
        resetForm();
        errorLabel.setText("Edit cancelled");
        errorLabel.setForeground(new Color(245, 158, 11));
    }

    private void resetForm() {
        selectedGrade = null;
        gradeField.setText("");
        errorLabel.setText("");
        errorLabel.setForeground(Color.RED);

        addButton.setVisible(true);
        updateButton.setVisible(false);
        cancelButton.setVisible(false);

        if (studentCombo.getSelectedItem() != null) {
            onStudentSelected();
        }
    }

    private String getTeacherNameForSubject(Subject subject) {
        try {
            if (subject != null && subject.getTeacherId() > 0) {
                Teacher teacher = teacherDAO.getTeacherById(subject.getTeacherId());
                return (teacher != null) ? teacher.getName() : "Not Assigned";
            }
        } catch (Exception e) {
            System.err.println("Error getting teacher: " + e.getMessage());
        }
        return "Not Assigned";
    }

    private void updateStats() {
        try {
            int totalGrades = gradeDAO.getTotalGrades();
            double averageGrade = gradeDAO.getAverageGrade();
            int topPerformers = countTopPerformers();

            statsLabel.setText(String.format("📊 Grades: %d | Average: %.1f | 🏆 Top: %d",
                    totalGrades, averageGrade, topPerformers));
        } catch (Exception e) {
            statsLabel.setText("Error loading statistics");
        }
    }
    
    private int countTopPerformers() {
        try {
            List<Student> allStudents = studentDAO.getAllStudents();
            int count = 0;
            
            for (Student student : allStudents) {
                double average = calculateAverageGrade(student.getStudentId());
                if (average >= 85.0) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    private double calculateAverageGrade(int studentId) {
        try {
            List<Grade> grades = gradeDAO.getGradesByStudent(studentId);
            if (grades.isEmpty()) return 0.0;
            
            double total = 0;
            for (Grade grade : grades) {
                total += grade.getGrade();
            }
            return total / grades.size();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void showTopPerformers() {
        try {
            List<Student> allStudents = studentDAO.getAllStudents();
            List<Student> topPerformers = new ArrayList<>();
            
            for (Student student : allStudents) {
                List<Grade> studentGrades = gradeDAO.getGradesByStudent(student.getStudentId());
                
                if (studentGrades.isEmpty()) {
                    continue;
                }
                
                double total = 0;
                for (Grade grade : studentGrades) {
                    total += grade.getGrade();
                }
                double average = total / studentGrades.size();
                
                if (average >= 85.0) {
                    topPerformers.add(student);
                }
            }
            
            if (topPerformers.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No top performers found!\n\n" +
                    "Top performers are students with an average grade of 85.0 or higher.",
                    "No Top Performers",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            displayTopPerformersTable(topPerformers);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading top performers: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayTopPerformersTable(List<Student> topPerformers) {
        String[] columns = {"Rank", "Student Name", "Program", "Year", "Average Grade", "Status"};
        DefaultTableModel topTableModel = new DefaultTableModel(columns, 0);
        
        int rank = 1;
        for (Student student : topPerformers) {
            double averageGrade = calculateAverageGrade(student.getStudentId());
            String programCode = getProgramCode(student.getProgramId());
            int yearLevel = student.getYearLevel();
            
            String status;
            if (averageGrade >= 95) {
                status = "🌟 EXCELLENT";
            } else if (averageGrade >= 90) {
                status = "🎓 OUTSTANDING";
            } else {
                status = "👍 VERY GOOD";
            }
            
            topTableModel.addRow(new Object[] {
                "#" + rank,
                student.getName(),
                programCode,
                yearLevel + " Year",
                String.format("%.2f/100", averageGrade),
                status
            });
            rank++;
        }
        
        JTable topTable = new JTable(topTableModel);
        topTable.setRowHeight(35);
        topTable.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(topTable);
        scrollPane.setPreferredSize(new Dimension(700, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane,
            "🎓 Top Performing Students Report",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== INNER CLASSES ====================

    class GradeValueRenderer extends DefaultTableCellRenderer {
        public GradeValueRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            try {
                String gradeStr = (String) value;
                double gradeValue = Double.parseDouble(gradeStr);

                if (gradeValue >= 95) {
                    setBackground(new Color(220, 252, 231));
                    setForeground(new Color(21, 128, 61));
                } else if (gradeValue >= 90) {
                    setBackground(new Color(254, 249, 195));
                    setForeground(new Color(180, 83, 9));
                } else if (gradeValue >= 85) {
                    setBackground(new Color(219, 234, 254));
                    setForeground(new Color(30, 64, 175));
                } else if (gradeValue >= 80) {
                    setBackground(new Color(254, 226, 226));
                    setForeground(new Color(185, 28, 28));
                } else if (gradeValue >= 70) {
                    setBackground(new Color(254, 202, 202));
                    setForeground(new Color(153, 27, 27));
                } else {
                    setBackground(new Color(253, 164, 175));
                    setForeground(new Color(153, 27, 27));
                }

            } catch (NumberFormatException e) {
                setBackground(Color.WHITE);
                setForeground(new Color(30, 41, 59));
            }

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));

            return this;
        }
    }

    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editBtn;
        private JButton deleteBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setBackground(Color.WHITE);

            editBtn = new JButton("Edit");
            deleteBtn = new JButton("Delete");

            styleActionButton(editBtn, new Color(59, 130, 246), Color.WHITE, 70);
            styleActionButton(deleteBtn, new Color(239, 68, 68), Color.WHITE, 80);

            add(editBtn);
            add(deleteBtn);
        }

        private void styleActionButton(JButton button, Color bgColor, Color fgColor, int width) {
            button.setFont(new Font("Arial", Font.BOLD, 11));
            button.setBackground(bgColor);
            button.setForeground(fgColor);
            button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            button.setFocusPainted(false);
            button.setPreferredSize(new Dimension(width, 30));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JPanel panel;
        protected JButton editBtn;
        protected JButton deleteBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(Color.WHITE);

            editBtn = new JButton("Edit");
            deleteBtn = new JButton("Delete");

            styleTableButton(editBtn, new Color(59, 130, 246), Color.WHITE, 70);
            styleTableButton(deleteBtn, new Color(239, 68, 68), Color.WHITE, 80);

            panel.add(editBtn);
            panel.add(deleteBtn);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                handleEditAction(currentRow);
            });

            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                handleDeleteAction(currentRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private void handleEditAction(int row) {
        try {
            String studentName = (String) tableModel.getValueAt(row, 0);
            String subjectName = (String) tableModel.getValueAt(row, 1);

            Student student = findStudentByName(studentName);
            Subject subject = findSubjectByName(subjectName);

            if (student == null || subject == null) {
                errorLabel.setText("Error: Could not find student or subject!");
                return;
            }

            selectedGrade = gradeDAO.getGradeByStudentAndSubject(student.getStudentId(), subject.getSubjectId());

            if (selectedGrade == null) {
                errorLabel.setText("Error: Grade not found in database!");
                return;
            }

            studentCombo.setSelectedItem(student);
            subjectCombo.setSelectedItem(subject);
            gradeField.setText(String.format("%.1f", selectedGrade.getGrade()));

            addButton.setVisible(false);
            updateButton.setVisible(true);
            cancelButton.setVisible(true);

            errorLabel.setText("Editing grade for " + studentName + " in " + subjectName);
            errorLabel.setForeground(new Color(59, 130, 246));

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error loading grade for editing: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteAction(int row) {
        try {
            String studentName = (String) tableModel.getValueAt(row, 0);
            String subjectName = (String) tableModel.getValueAt(row, 1);
            String gradeValue = (String) tableModel.getValueAt(row, 3);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "⚠️ Are you sure you want to delete this grade?\n\n" +
                            "Student: " + studentName + "\n" +
                            "Subject: " + subjectName + "\n" +
                            "Grade: " + gradeValue + "\n\n" +
                            "This action cannot be undone!",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                Student student = findStudentByName(studentName);
                Subject subject = findSubjectByName(subjectName);

                if (student != null && subject != null) {
                    Grade grade = gradeDAO.getGradeByStudentAndSubject(student.getStudentId(), subject.getSubjectId());
                    boolean success = false;

                    if (grade != null) {
                        success = gradeDAO.deleteGrade(grade.getId());
                    }

                    if (success) {
                        JOptionPane.showMessageDialog(this,
                                "✅ Grade deleted successfully!",
                                "Delete Successful",
                                JOptionPane.INFORMATION_MESSAGE);

                        if (currentStudentId > 0 && currentStudentId == student.getStudentId()) {
                            loadGradesForStudent(currentStudentId);
                        } else {
                            loadAllGrades();
                        }

                        resetForm();
                        errorLabel.setText("✓ Grade deleted successfully!");
                        errorLabel.setForeground(new Color(34, 197, 94));
                    } else {
                        errorLabel.setText("Failed to delete grade from database!");
                    }
                }
            }
        } catch (Exception e) {
            errorLabel.setText("Database error: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error deleting grade: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Student findStudentByName(String name) {
        for (Student student : students) {
            if (student.getName().equals(name)) {
                return student;
            }
        }
        return null;
    }

    private Subject findSubjectByName(String name) {
        for (Subject subject : allSubjects) {
            if (subject.getName().equals(name)) {
                return subject;
            }
        }
        return null;
    }

    private void styleTableButton(JButton button, Color bgColor, Color fgColor, int width) {
        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(width, 30));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }
}