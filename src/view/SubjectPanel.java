package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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

import dao.ProgramDAO;
import dao.SubjectDAO;
import dao.TeacherDAO;
import model.Program;
import model.Subject;
import model.Teacher;

public class SubjectPanel extends JPanel {

    private ArrayList<Subject> subjects;
    private Subject selectedSubject;
    private ArrayList<Teacher> teachers;

    // Form fields
    private JTextField nameField;
    private JTextField unitsField;
    private JComboBox<Program> programComboBox;
    private JComboBox<String> yearLevelComboBox;
    private JComboBox<Teacher> teacherComboBox;
    private JLabel errorLabel;

    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton cancelButton;

    // Table
    private JTable subjectTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    // Filter components
    private JComboBox<Program> programFilterComboBox;
    private JComboBox<String> yearFilterComboBox;
    private JButton filterButton;
    private JButton clearFilterButton;

    // Panels
    private JPanel formPanel;
    private JPanel statsPanel;
    private JPanel filterPanel;

    // DAOs
    private SubjectDAO subjectDAO;
    private ProgramDAO programDAO;
    private TeacherDAO teacherDAO;

    // Colors for notifications
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private static final Color ERROR_COLOR = new Color(239, 68, 68);
    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);

    public SubjectPanel(ArrayList<Subject> subjects) {
        this.subjects = subjects;
        this.subjectDAO = new SubjectDAO();
        this.programDAO = new ProgramDAO();
        this.teacherDAO = new TeacherDAO();
        this.teachers = new ArrayList<>();

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        initHeader();
        initFilterSection();
        initStatsSection();
        initTable();
        initForm();
        setupLayout();
    }

    // =============================================
    // NEW METHOD: Refresh Teacher List
    // =============================================
    public void refreshTeacherList() {
        loadTeachersIntoComboBox();
    }

    // =============================================
    // NEW METHOD: Refresh All Data
    // =============================================
    public void refreshAllData() {
        loadSubjectsIntoTable();
        loadTeachersIntoComboBox();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("Subject Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Manage subjects with teacher assignments");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
    }

    private void initFilterSection() {
        filterPanel = new JPanel(new BorderLayout());
        filterPanel.setBackground(new Color(248, 250, 252));
        filterPanel.setBorder(new EmptyBorder(0, 20, 10, 20));

        JPanel filterControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterControls.setBackground(new Color(248, 250, 252));

        // Filter by Program
        JLabel programFilterLabel = new JLabel("Filter by Program:");
        programFilterLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        programFilterComboBox = new JComboBox<>();
        programFilterComboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        programFilterComboBox.setBackground(Color.WHITE);
        programFilterComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        programFilterComboBox.setPreferredSize(new Dimension(180, 35));

        // Load programs into filter
        loadProgramsIntoFilter();

        // Filter by Year Level
        JLabel yearFilterLabel = new JLabel("Filter by Year Level:");
        yearFilterLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        yearFilterComboBox = new JComboBox<>(
                new String[] { "All Years", "1st Year", "2nd Year", "3rd Year", "4th Year" });
        yearFilterComboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        yearFilterComboBox.setBackground(Color.WHITE);
        yearFilterComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        yearFilterComboBox.setPreferredSize(new Dimension(150, 35));

        // Filter Button
        filterButton = new JButton("Apply Filter");
        filterButton.setFont(new Font("Arial", Font.BOLD, 13));
        filterButton.setBackground(new Color(59, 130, 246));
        filterButton.setForeground(Color.WHITE);
        filterButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        filterButton.setFocusPainted(false);
        filterButton.addActionListener(e -> handleFilter());

        // Clear Filter Button
        clearFilterButton = new JButton("Clear Filter");
        clearFilterButton.setFont(new Font("Arial", Font.PLAIN, 13));
        clearFilterButton.setBackground(Color.WHITE);
        clearFilterButton.setForeground(new Color(59, 130, 246));
        clearFilterButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        clearFilterButton.setFocusPainted(false);
        clearFilterButton.addActionListener(e -> handleClearFilter());

        filterControls.add(programFilterLabel);
        filterControls.add(programFilterComboBox);
        filterControls.add(Box.createRigidArea(new Dimension(20, 0)));
        filterControls.add(yearFilterLabel);
        filterControls.add(yearFilterComboBox);
        filterControls.add(Box.createRigidArea(new Dimension(20, 0)));
        filterControls.add(filterButton);
        filterControls.add(clearFilterButton);

        filterPanel.add(filterControls, BorderLayout.CENTER);
    }

    private void initStatsSection() {
        statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBackground(new Color(248, 250, 252));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        // Total Subjects Card
        JPanel totalSubjectsCard = createStatsCard("Total Subjects", "0", "Available in curriculum",
                new Color(59, 130, 246));

        // Total Units Card
        JPanel totalUnitsCard = createStatsCard("Total Units", "0", "Combined credit units",
                new Color(16, 185, 129));

        // Assigned Teachers Card
        JPanel teachersCard = createStatsCard("Assigned Teachers", "0", "Teachers with subjects",
                new Color(245, 158, 11));

        statsPanel.add(totalSubjectsCard);
        statsPanel.add(totalUnitsCard);
        statsPanel.add(teachersCard);
    }

    private void setupLayout() {
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(new Color(248, 250, 252));
        mainContent.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Create center panel for vertical stacking
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(248, 250, 252));

        // Add filter panel
        centerPanel.add(filterPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Stretch stats panel
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.setBackground(new Color(248, 250, 252));
        statsWrapper.add(statsPanel, BorderLayout.CENTER);
        statsWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        centerPanel.add(statsWrapper);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Add table title
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(248, 250, 252));
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        titlePanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel tableTitle = new JLabel("Subject Records");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(new Color(30, 41, 59));
        tableTitle.setBorder(new EmptyBorder(0, 0, 5, 0));

        JLabel tableSubtitle = new JLabel("Subjects filtered by selected program and year level");
        tableSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        tableSubtitle.setForeground(new Color(100, 116, 139));
        tableSubtitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(new Color(248, 250, 252));
        titles.add(tableTitle);
        titles.add(tableSubtitle);

        titlePanel.add(titles, BorderLayout.WEST);
        centerPanel.add(titlePanel);

        // Add table
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(new Color(248, 250, 252));
        tableWrapper.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        tableWrapper.setBorder(new EmptyBorder(0, 20, 0, 20));

        tableScrollPane.setPreferredSize(new Dimension(0, 250));
        tableWrapper.add(tableScrollPane, BorderLayout.CENTER);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        centerPanel.add(tableWrapper);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Add form panel
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(248, 250, 252));
        formWrapper.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        formWrapper.setBorder(new EmptyBorder(0, 20, 20, 20));
        formWrapper.add(formPanel, BorderLayout.CENTER);

        centerPanel.add(formWrapper);

        // Add all to main content
        mainContent.add(centerPanel, BorderLayout.CENTER);

        // Add scroll pane
        JScrollPane mainScrollPane = new JScrollPane(mainContent);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScrollPane.setBackground(new Color(248, 250, 252));

        add(mainScrollPane, BorderLayout.CENTER);
    }

    private JPanel createStatsCard(String title, String value, String description, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setOpaque(true);

        // Title - CENTERED
        JLabel titleLabel = new JLabel(" " + title + " ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBackground(color);
        titleLabel.setOpaque(true);
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(titleLabel);

        content.add(Box.createRigidArea(new Dimension(0, 15)));

        // Value - CENTERED
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(valueLabel);

        content.add(Box.createRigidArea(new Dimension(0, 10)));

        // Description - CENTERED
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(new Color(148, 163, 184));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(descLabel);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(Color.WHITE);
        centerWrapper.add(content);

        card.add(centerWrapper, BorderLayout.CENTER);

        return card;
    }

    private void initTable() {
        String[] columns = { "Subject ID", "Subject Name", "Program", "Year", "Units", "Assigned Teacher", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only Actions column is editable
            }
        };

        subjectTable = new JTable(tableModel);
        subjectTable.setRowHeight(40);
        subjectTable.setFont(new Font("Arial", Font.PLAIN, 12));
        subjectTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        subjectTable.getTableHeader().setBackground(new Color(241, 245, 249));
        subjectTable.getTableHeader().setForeground(new Color(30, 41, 59));
        subjectTable.setShowGrid(true);
        subjectTable.setGridColor(new Color(226, 232, 240));
        subjectTable.setIntercellSpacing(new Dimension(0, 0));

        // Set column widths
        subjectTable.getColumnModel().getColumn(0).setPreferredWidth(80); // Subject ID
        subjectTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Subject Name
        subjectTable.getColumnModel().getColumn(2).setPreferredWidth(80); // Program
        subjectTable.getColumnModel().getColumn(3).setPreferredWidth(70); // Year
        subjectTable.getColumnModel().getColumn(4).setPreferredWidth(70); // Units
        subjectTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Assigned Teacher
        subjectTable.getColumnModel().getColumn(6).setPreferredWidth(150); // Actions

        // Center align all columns except Name and Teacher
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        for (int i = 0; i < subjectTable.getColumnCount(); i++) {
            if (i == 1 || i == 5) { // Subject Name and Teacher columns
                subjectTable.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
            } else {
                subjectTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Load subjects
        loadSubjectsIntoTable();

        // Custom renderer and editor for Actions column
        subjectTable.getColumnModel().getColumn(6).setCellRenderer(new ActionsRenderer());
        subjectTable.getColumnModel().getColumn(6).setCellEditor(new ActionsEditor(new JCheckBox()));

        tableScrollPane = new JScrollPane(subjectTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
    }

    private void loadSubjectsIntoTable() {
        try {
            tableModel.setRowCount(0);
            subjects.clear();

            // Get all subjects from database
            List<Subject> subjectList = subjectDAO.getAllSubjects();

            for (Subject subject : subjectList) {
                subjects.add(subject);

                String yearText = getYearText(subject.getYearLevel());
                String teacherName = "Not Assigned";
                if (subject.getTeacherId() > 0) {
                    Teacher teacher = teacherDAO.getTeacherById(subject.getTeacherId());
                    if (teacher != null) {
                        teacherName = teacher.getName();
                    }
                }

                tableModel.addRow(new Object[] {
                        "SUB" + String.format("%03d", subject.getSubjectId()),
                        subject.getName(),
                        subject.getProgramCode(),
                        yearText,
                        subject.getUnits() + " Units",
                        teacherName,
                        "" // Empty for Actions
                });
            }

            updateStats();

        } catch (Exception e) {
            System.err.println("Error loading subjects: " + e.getMessage());
            errorLabel.setText("Error loading subjects: " + e.getMessage());
            e.printStackTrace();

            // Fallback to sample data if database fails
            loadSampleData();
        }
    }

    private void loadSampleData() {
        // Sample data with teacher assignments
        String[][] sampleSubjects = {
                // BSIT Year 1
                { "SUB101", "Introduction to Computing", "BSIT", "1st Year", "3 Units", "Dr. John Smith" },
                { "SUB102", "Programming Fundamentals", "BSIT", "1st Year", "3 Units", "Prof. Maria Garcia" },
                { "SUB103", "Discrete Mathematics", "BSIT", "1st Year", "3 Units", "Dr. Robert Chen" },

                // BSIT Year 2
                { "SUB201", "Data Structures", "BSIT", "2nd Year", "3 Units", "Prof. Sarah Johnson" },
                { "SUB202", "Object-Oriented Programming", "BSIT", "2nd Year", "3 Units", "Dr. Michael Brown" },
                { "SUB203", "Database Management", "BSIT", "2nd Year", "3 Units", "Prof. Lisa Wang" },

                // BSBA Year 1
                { "SUB501", "Introduction to Business", "BSBA", "1st Year", "3 Units", "Dr. David Wilson" },
                { "SUB502", "Principles of Management", "BSBA", "1st Year", "3 Units", "Prof. Emily Davis" },
                { "SUB503", "Business Math", "BSBA", "1st Year", "3 Units", "Dr. James Taylor" },

                // BSBA Year 2
                { "SUB601", "Marketing Principles", "BSBA", "2nd Year", "3 Units", "Prof. Jennifer Lee" },
                { "SUB602", "Financial Accounting", "BSBA", "2nd Year", "3 Units", "Dr. Thomas Anderson" },
                { "SUB603", "Business Statistics", "BSBA", "2nd Year", "3 Units", "Prof. Susan Martinez" },
        };

        // Add sample subjects
        for (String[] subject : sampleSubjects) {
            tableModel.addRow(new Object[] {
                    subject[0], subject[1], subject[2], subject[3], subject[4], subject[5], ""
            });
        }

        updateStats();
    }

    private void updateStats() {
        try {
            // Calculate based on CURRENTLY DISPLAYED table rows
            int totalSubjects = tableModel.getRowCount();
            int totalUnits = 0;
            Set<String> assignedTeachers = new HashSet<>();

            for (int i = 0; i < totalSubjects; i++) {
                try {
                    // Calculate units
                    String unitsText = (String) tableModel.getValueAt(i, 4);
                    if (unitsText != null && unitsText.contains("Units")) {
                        String unitsStr = unitsText.replace(" Units", "").trim();
                        totalUnits += Integer.parseInt(unitsStr);
                    }

                    // Count unique teachers
                    String teacherName = (String) tableModel.getValueAt(i, 5);
                    if (teacherName != null && !teacherName.equals("Not Assigned")) {
                        assignedTeachers.add(teacherName);
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid units
                }
            }

            double averageUnits = totalSubjects > 0 ? (double) totalUnits / totalSubjects : 0.0;

            // Update stats cards
            updateStatsCard(0, String.valueOf(totalSubjects));
            updateStatsCard(1, String.valueOf(totalUnits));
            updateStatsCard(2, String.valueOf(assignedTeachers.size()));

        } catch (Exception e) {
            System.err.println("Error in updateStats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleFilter() {
        Program selectedProgram = (Program) programFilterComboBox.getSelectedItem();
        String selectedYear = (String) yearFilterComboBox.getSelectedItem();

        if (selectedProgram == null || selectedYear == null) {
            return;
        }

        // Show all if "All Programs" selected
        boolean filterByProgram = selectedProgram.getProgramId() != 0;
        boolean filterByYear = !"All Years".equals(selectedYear);

        // Clear current display
        tableModel.setRowCount(0);

        // Get all subjects from database first
        List<Subject> allSubjects;
        try {
            allSubjects = subjectDAO.getAllSubjects();
            subjects.clear();
            subjects.addAll(allSubjects);
        } catch (Exception e) {
            System.err.println("Error loading subjects: " + e.getMessage());
            loadSampleData(); // Fallback to sample data
            allSubjects = subjects;
        }

        // Apply filters
        for (Subject subject : allSubjects) {
            boolean matchesProgram = !filterByProgram ||
                    subject.getProgramCode().equals(selectedProgram.getProgramCode());

            boolean matchesYear = !filterByYear ||
                    getYearText(subject.getYearLevel()).equals(selectedYear);

            if (matchesProgram && matchesYear) {
                String yearText = getYearText(subject.getYearLevel());
                String teacherName = "Not Assigned";
                if (subject.getTeacherId() > 0) {
                    Teacher teacher = teacherDAO.getTeacherById(subject.getTeacherId());
                    if (teacher != null) {
                        teacherName = teacher.getName();
                    }
                }

                tableModel.addRow(new Object[] {
                        "SUB" + String.format("%03d", subject.getSubjectId()),
                        subject.getName(),
                        subject.getProgramCode(),
                        yearText,
                        subject.getUnits() + " Units",
                        teacherName,
                        "" // Empty for Actions
                });
            }
        }

        // Update statistics based on FILTERED results
        updateStats();
    }

    private void updateStatsCard(int cardIndex, String value) {
        try {
            if (statsPanel != null && cardIndex < statsPanel.getComponentCount()) {
                JPanel card = (JPanel) statsPanel.getComponent(cardIndex);
                if (card != null) {
                    Component[] components = card.getComponents();
                    for (Component comp : components) {
                        if (comp instanceof JPanel) {
                            JPanel innerPanel = (JPanel) comp;
                            Component[] innerComponents = innerPanel.getComponents();
                            for (Component innerComp : innerComponents) {
                                if (innerComp instanceof JPanel) {
                                    JPanel contentPanel = (JPanel) innerComp;
                                    Component[] contentComponents = contentPanel.getComponents();
                                    for (int i = 0; i < contentComponents.length; i++) {
                                        if (contentComponents[i] instanceof JLabel) {
                                            JLabel label = (JLabel) contentComponents[i];
                                            if (i > 0 && label.getText() != null) {
                                                label.setText(value);
                                                return;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating card " + cardIndex + ": " + e.getMessage());
        }
    }

    private void initForm() {
        formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Form title
        JLabel formTitle = new JLabel("Add/Edit Subject");
        formTitle.setFont(new Font("Arial", Font.BOLD, 18));
        formTitle.setForeground(new Color(30, 41, 59));
        formTitle.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel formSubtitle = new JLabel("Add new subjects with teacher assignments");
        formSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        formSubtitle.setForeground(new Color(100, 116, 139));
        formSubtitle.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Form fields
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Subject Name Field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        fieldsPanel.add(new JLabel("Subject Name:"), gbc);
        nameField = new JTextField(20);
        nameField.setFont(new Font("Arial", Font.PLAIN, 14));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fieldsPanel.add(nameField, gbc);

        // Program Field
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Program:"), gbc);
        programComboBox = new JComboBox<>();
        programComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        programComboBox.setBackground(Color.WHITE);
        programComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        programComboBox.setPreferredSize(new Dimension(200, 40));

        // Load programs into combo box
        loadProgramsIntoComboBox();

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fieldsPanel.add(programComboBox, gbc);

        // Year Level Field
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Year Level:"), gbc);
        yearLevelComboBox = new JComboBox<>(new String[] { "1st Year", "2nd Year", "3rd Year", "4th Year" });
        yearLevelComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        yearLevelComboBox.setBackground(Color.WHITE);
        yearLevelComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fieldsPanel.add(yearLevelComboBox, gbc);

        // Units Field
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Units:"), gbc);
        unitsField = new JTextField(20);
        unitsField.setFont(new Font("Arial", Font.PLAIN, 14));
        unitsField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fieldsPanel.add(unitsField, gbc);

        // Teacher Field (NEW)
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Assigned Teacher:"), gbc);
        teacherComboBox = new JComboBox<>();
        teacherComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        teacherComboBox.setBackground(Color.WHITE);
        teacherComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        teacherComboBox.setPreferredSize(new Dimension(200, 40));

        // Load teachers into combo box
        loadTeachersIntoComboBox();

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fieldsPanel.add(teacherComboBox, gbc);

        // Error Label
        errorLabel = new JLabel();
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        fieldsPanel.add(errorLabel, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);

        addButton = new JButton("Add Subject");
        updateButton = new JButton("Update");
        cancelButton = new JButton("Cancel");

        // Style buttons
        styleButton(addButton, new Color(59, 130, 246));
        styleButton(updateButton, new Color(16, 185, 129));
        styleButton(cancelButton, new Color(239, 68, 68));

        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);
        updateButton.setForeground(Color.WHITE);
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);
        gbc.gridy++;
        gbc.gridwidth = 2;
        fieldsPanel.add(buttonPanel, gbc);

        // Fill remaining space
        gbc.gridy++;
        gbc.weighty = 1.0;
        fieldsPanel.add(new JPanel(), gbc);

        // Add information panels
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(1, 2, 15, 0));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // BSIT Teachers
        JPanel bsitPanel = createInfoPanel("BSIT Department Teachers", new String[] {
                "Dr. John Smith",
                "Prof. Maria Garcia",
                "Dr. Robert Chen",
                "Prof. Sarah Johnson"
        });

        // BSBA Teachers
        JPanel bsbaPanel = createInfoPanel("BSBA Department Teachers", new String[] {
                "Dr. David Wilson",
                "Prof. Emily Davis",
                "Dr. James Taylor",
                "Prof. Jennifer Lee"
        });

        infoPanel.add(bsitPanel);
        infoPanel.add(bsbaPanel);

        // Add all components to form panel
        JPanel formContent = new JPanel(new BorderLayout(10, 10));
        formContent.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(formTitle, BorderLayout.NORTH);
        titlePanel.add(formSubtitle, BorderLayout.SOUTH);

        formContent.add(titlePanel, BorderLayout.NORTH);
        formContent.add(fieldsPanel, BorderLayout.CENTER);
        formContent.add(infoPanel, BorderLayout.SOUTH);

        formPanel.add(formContent, BorderLayout.CENTER);

        // Add listeners
        addButton.addActionListener(e -> handleAddSubject());
        updateButton.addActionListener(e -> handleUpdateSubject());
        cancelButton.addActionListener(e -> resetForm());
    }

    private void loadTeachersIntoComboBox() {
        try {
            teacherComboBox.removeAllItems();

            // Add "No Teacher" option
            teacherComboBox.addItem(new Teacher(0, "No Teacher Assigned", "N/A", "N/A", "N/A"));

            // Load teachers from database - FIXED VERSION
            List<Teacher> teacherList = teacherDAO.getAllTeachers();
            teachers.clear();
            teachers.addAll(teacherList); // Update the teachers list

            if (teachers != null && !teachers.isEmpty()) {
                for (Teacher teacher : teachers) {
                    // Filter for BSIT and BSBA departments
                    String dept = teacher.getDepartment() != null ? teacher.getDepartment().toUpperCase() : "";
                    if (dept.contains("BSIT") || dept.contains("BSBA") || dept.contains("INFORMATION")
                            || dept.contains("BUSINESS")) {
                        teacherComboBox.addItem(teacher);
                    }
                }
            } else {
                // Add sample teachers if database is empty
                addSampleTeachers();
            }

            teacherComboBox.setSelectedIndex(0);

        } catch (Exception e) {
            System.err.println("Error loading teachers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addSampleTeachers() {
        // Add sample teachers for demonstration
        teacherComboBox.addItem(
                new Teacher(1, "Dr. John Smith", "BSIT", "john.smith@university.edu", "09123456789"));
        teacherComboBox.addItem(
                new Teacher(2, "Prof. Maria Garcia", "BSIT", "maria.garcia@university.edu", "09234567890"));
        teacherComboBox.addItem(
                new Teacher(3, "Dr. Robert Chen", "BSIT", "robert.chen@university.edu", "09345678901"));
        teacherComboBox.addItem(new Teacher(4, "Prof. Sarah Johnson", "BSIT", "sarah.johnson@university.edu",
                "09456789012"));
        teacherComboBox.addItem(
                new Teacher(5, "Dr. David Wilson", "BSBA", "david.wilson@university.edu", "09567890123"));
        teacherComboBox.addItem(
                new Teacher(6, "Prof. Emily Davis", "BSBA", "emily.davis@university.edu", "09678901234"));
        teacherComboBox.addItem(
                new Teacher(7, "Dr. James Taylor", "BSBA", "james.taylor@university.edu", "09789012345"));
        teacherComboBox.addItem(
                new Teacher(8, "Prof. Jennifer Lee", "BSBA", "jennifer.lee@university.edu", "09890123456"));
    }

    private boolean isTeacherDepartmentCompatible(Teacher teacher, String programCode) {
        if (teacher == null || teacher.getDepartment() == null) {
            return false;
        }
        
        String teacherDept = teacher.getDepartment().toUpperCase().trim();
        String subjectProgram = programCode.toUpperCase().trim();
        
        // BSIT teachers can only teach BSIT subjects
        if (teacherDept.contains("BSIT") && subjectProgram.equals("BSIT")) {
            return true;
        }
        // BSBA teachers can only teach BSBA subjects
        if (teacherDept.contains("BSBA") && subjectProgram.equals("BSBA")) {
            return true;
        }
        
        // Allow cross-department if teacher has both (e.g., "BSIT/BSBA")
        if (teacherDept.contains("BSIT") && teacherDept.contains("BSBA")) {
            return true;
        }
        
        return false;
    }

    private boolean isTeacherAlreadyAssigned(int teacherId, int yearLevel, String programCode, int excludeSubjectId) {
        for (Subject subject : subjects) {
            // Skip the subject we're updating
            if (excludeSubjectId > 0 && subject.getSubjectId() == excludeSubjectId) {
                continue;
            }

            // Check if teacher is already assigned to another subject in the SAME YEAR
            // LEVEL
            // (teacher can teach in different programs, but not multiple subjects in same
            // year)
            if (subject.getTeacherId() == teacherId &&
                    subject.getYearLevel() == yearLevel &&
                    subject.getProgramCode().equals(programCode)) {
                return true;
            }
        }
        return false;
    }

    private void loadProgramsIntoFilter() {
        try {
            programFilterComboBox.removeAllItems();

            // Add "All Programs" option
            Program allPrograms = new Program(0, "All Programs", "Shows all programs");
            programFilterComboBox.addItem(allPrograms);

            try {
                // Get all programs from database
                List<Program> programs = programDAO.getAllPrograms();

                if (programs != null && !programs.isEmpty()) {
                    for (Program program : programs) {
                        String programCode = program.getProgramCode() != null
                                ? program.getProgramCode().toUpperCase().trim()
                                : "";

                        // ONLY accept BSIT and BSBA
                        if ("BSIT".equals(programCode) || "BSBA".equals(programCode)) {
                            programFilterComboBox.addItem(program);
                        }
                    }

                    // If BSIT missing, add default
                    boolean bsitFound = false;
                    boolean bsbaFound = false;
                    for (int i = 0; i < programFilterComboBox.getItemCount(); i++) {
                        Program p = (Program) programFilterComboBox.getItemAt(i);
                        if ("BSIT".equals(p.getProgramCode()))
                            bsitFound = true;
                        if ("BSBA".equals(p.getProgramCode()))
                            bsbaFound = true;
                    }

                    if (!bsitFound) {
                        Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                        programFilterComboBox.addItem(bsit);
                    }

                    if (!bsbaFound) {
                        Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");
                        programFilterComboBox.addItem(bsba);
                    }

                } else {
                    // Add default programs
                    Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                    Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

                    programFilterComboBox.addItem(bsit);
                    programFilterComboBox.addItem(bsba);
                }

            } catch (Exception e) {
                // Fallback to hardcoded values
                Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

                programFilterComboBox.addItem(bsit);
                programFilterComboBox.addItem(bsba);
            }

            programFilterComboBox.setSelectedIndex(0);

        } catch (Exception e) {
            System.err.println("Error in loadProgramsIntoFilter: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadProgramsIntoComboBox() {
        try {
            programComboBox.removeAllItems();

            try {
                // Get all programs from database
                List<Program> programs = programDAO.getAllPrograms();

                if (programs != null && !programs.isEmpty()) {
                    boolean bsitAdded = false;
                    boolean bsbaAdded = false;

                    for (Program program : programs) {
                        String programCode = program.getProgramCode() != null
                                ? program.getProgramCode().toUpperCase().trim()
                                : "";

                        // ONLY accept BSIT and BSBA
                        if ("BSIT".equals(programCode)) {
                            programComboBox.addItem(program);
                            bsitAdded = true;
                        } else if ("BSBA".equals(programCode)) {
                            programComboBox.addItem(program);
                            bsbaAdded = true;
                        }
                    }

                    // If BSIT missing, add default
                    if (!bsitAdded) {
                        Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                        programComboBox.addItem(bsit);
                    }

                    // If BSBA missing, add default
                    if (!bsbaAdded) {
                        Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");
                        programComboBox.addItem(bsba);
                    }

                } else {
                    // Add default programs
                    Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                    Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

                    programComboBox.addItem(bsit);
                    programComboBox.addItem(bsba);
                }

            } catch (Exception e) {
                // Fallback to hardcoded values
                Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

                programComboBox.addItem(bsit);
                programComboBox.addItem(bsba);
            }

            programComboBox.setSelectedIndex(0);

        } catch (Exception e) {
            System.err.println("Error in loadProgramsIntoComboBox: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JPanel createInfoPanel(String title, String[] items) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(Color.WHITE);

        for (String item : items) {
            JLabel itemLabel = new JLabel("• " + item);
            itemLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            itemLabel.setForeground(new Color(71, 85, 105));
            itemLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemsPanel.add(itemLabel);
            itemsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(itemsPanel, BorderLayout.CENTER);

        return panel;
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorderPainted(false);

        // Remove existing mouse listeners
        for (var listener : button.getMouseListeners()) {
            button.removeMouseListener(listener);
        }

        // Add new mouse listener
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                }
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker().darker());
                }
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }
        });

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                b.setForeground(Color.WHITE);
                super.paint(g, c);
            }
        });

        button.repaint();
    }

    private void handleAddSubject() {
        String name = nameField.getText().trim();
        String unitsStr = unitsField.getText().trim();

        // Get selected program
        Program selectedProgram = (Program) programComboBox.getSelectedItem();
        if (selectedProgram == null || selectedProgram.getProgramId() == 0) {
            errorLabel.setText("Please select a program!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }
        String programCode = selectedProgram.getProgramCode();

        // Get selected year level
        String yearText = (String) yearLevelComboBox.getSelectedItem();
        int yearLevel = getYearLevelFromText(yearText);

        // Get selected teacher
        Teacher selectedTeacher = (Teacher) teacherComboBox.getSelectedItem();
        int teacherId = 0;
        String teacherName = "Not Assigned";
        if (selectedTeacher != null && selectedTeacher.getTeacherId() > 0) {
            teacherId = selectedTeacher.getTeacherId();
            teacherName = selectedTeacher.getName();
        }

        if (name.isEmpty() || unitsStr.isEmpty()) {
            errorLabel.setText("Subject name and units are required!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
            if (units < 1 || units > 6) {
                errorLabel.setText("Units must be between 1-6!");
                errorLabel.setForeground(ERROR_COLOR);

                JOptionPane.showMessageDialog(this,
                        "Invalid Units!\n\n" +
                                "Units must be between 1 and 6.\n" +
                                "Typical subject units:\n" +
                                "• 1-2 units: Laboratory subjects\n" +
                                "• 3 units: Regular lecture subjects\n" +
                                "• 4-6 units: Major/Capstone subjects",
                        "Invalid Units",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid units! Must be a number (1-6).");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }

        // STRICT DUPLICATE SUBJECT VALIDATION
        if (isDuplicateSubject(name, programCode, yearLevel, -1)) {
            String duplicateMessage = String.format(
                    "Subject '%s' already exists!\n\n" +
                            "Program: %s\n" +
                            "Year Level: %s\n\n" +
                            "Subjects must be unique per program and year level.",
                    name, programCode, yearText);

            errorLabel.setText("Duplicate subject found!");
            errorLabel.setForeground(ERROR_COLOR);

            JOptionPane.showMessageDialog(this,
                    duplicateMessage,
                    "Duplicate Subject",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // TEACHER DEPARTMENT COMPATIBILITY VALIDATION (NEW!)
        if (teacherId > 0 && !isTeacherDepartmentCompatible(selectedTeacher, programCode)) {
            String departmentError = String.format(
                    "⚠️ TEACHER DEPARTMENT MISMATCH!\n\n" +
                    "Teacher: %s\n" +
                    "Department: %s\n" +
                    "Subject Program: %s\n\n" +
                    "ASSIGNMENT RULES:\n" +
                    "• BSIT Department Teachers → BSIT Subjects Only\n" +
                    "• BSBA Department Teachers → BSBA Subjects Only\n" +
                    "• Cross-Department Teachers → Both BSIT & BSBA",
                    teacherName, selectedTeacher.getDepartment(), programCode);
            
            errorLabel.setText("Teacher cannot be assigned to this program!");
            errorLabel.setForeground(ERROR_COLOR);
            
            JOptionPane.showMessageDialog(this,
                    departmentError,
                    "Department Compatibility Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // TEACHER ASSIGNMENT VALIDATION (Existing - teacher can't teach same year twice)
        if (teacherId > 0 && isTeacherAlreadyAssigned(teacherId, yearLevel, programCode, -1)) {
            String teacherConflictMessage = String.format(
                    "Teacher '%s' is already assigned!\n\n" +
                            "Program: %s\n" +
                            "Year Level: %s\n\n" +
                            "A teacher can only teach one subject per year level in the same program.",
                    teacherName, programCode, yearText);

            errorLabel.setText("Teacher already assigned to this year level!");
            errorLabel.setForeground(ERROR_COLOR);

            JOptionPane.showMessageDialog(this,
                    teacherConflictMessage,
                    "Teacher Conflict",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Add to database via DAO
            Subject subject = new Subject(0, name, "", programCode, yearLevel, units);
            subject.setTeacherId(teacherId);

            boolean success = subjectDAO.addSubject(subject);

            if (success) {
                // SUCCESS NOTIFICATION
                String successMessage = String.format(
                        "Subject added successfully!\n\n" +
                                "Subject: %s\n" +
                                "Program: %s\n" +
                                "Year Level: %s\n" +
                                "Units: %d\n" +
                                "Teacher: %s\n\n" +
                                "The subject has been saved to the database.",
                        name, programCode, yearText, units, teacherName);

                JOptionPane.showMessageDialog(this,
                        successMessage,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Refresh table
                loadSubjectsIntoTable();

                // Update error label with success message
                errorLabel.setText("✓ Subject '" + name + "' added successfully!");
                errorLabel.setForeground(SUCCESS_COLOR);

                resetForm();
            } else {
                errorLabel.setText("Failed to add subject to database!");
                errorLabel.setForeground(ERROR_COLOR);

                JOptionPane.showMessageDialog(this,
                        "Database Error!\n\n" +
                                "Failed to save subject to database.\n" +
                                "Please try again or check database connection.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            errorLabel.setForeground(ERROR_COLOR);

            JOptionPane.showMessageDialog(this,
                    "Unexpected Error!\n\n" +
                            "Error: " + e.getMessage() + "\n" +
                            "Please check your input and try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void handleUpdateSubject() {
        if (selectedSubject == null) {
            errorLabel.setText("No subject selected for update!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }

        String name = nameField.getText().trim();
        String unitsStr = unitsField.getText().trim();

        // Get selected program
        Program selectedProgram = (Program) programComboBox.getSelectedItem();
        if (selectedProgram == null || selectedProgram.getProgramId() == 0) {
            errorLabel.setText("Please select a program!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }
        String programCode = selectedProgram.getProgramCode();

        // Get selected year level
        String yearText = (String) yearLevelComboBox.getSelectedItem();
        int yearLevel = getYearLevelFromText(yearText);

        // Get selected teacher
        Teacher selectedTeacher = (Teacher) teacherComboBox.getSelectedItem();
        int teacherId = 0;
        String teacherName = "Not Assigned";
        if (selectedTeacher != null && selectedTeacher.getTeacherId() > 0) {
            teacherId = selectedTeacher.getTeacherId();
            teacherName = selectedTeacher.getName();
        }

        if (name.isEmpty() || unitsStr.isEmpty()) {
            errorLabel.setText("Subject name and units are required!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
            if (units < 1 || units > 6) {
                errorLabel.setText("Units must be between 1-6!");
                errorLabel.setForeground(ERROR_COLOR);
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Invalid units!");
            errorLabel.setForeground(ERROR_COLOR);
            return;
        }

        // STRICT DUPLICATE VALIDATION FOR UPDATE
        if (isDuplicateSubject(name, programCode, yearLevel, selectedSubject.getSubjectId())) {
            String duplicateMessage = String.format(
                    "Cannot update: Subject '%s' already exists!\n\n" +
                            "Program: %s\n" +
                            "Year Level: %s\n\n" +
                            "Another subject with this name already exists for this program and year level.",
                    name, programCode, yearText);

            errorLabel.setText("Duplicate subject found!");
            errorLabel.setForeground(ERROR_COLOR);

            JOptionPane.showMessageDialog(this,
                    duplicateMessage,
                    "Duplicate Subject",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // TEACHER DEPARTMENT COMPATIBILITY VALIDATION FOR UPDATE (NEW!)
        if (teacherId > 0 && !isTeacherDepartmentCompatible(selectedTeacher, programCode)) {
            String departmentError = String.format(
                    "⚠️ TEACHER DEPARTMENT MISMATCH!\n\n" +
                    "Teacher: %s\n" +
                    "Department: %s\n" +
                    "Subject Program: %s\n\n" +
                    "Cannot update: Teacher cannot be assigned to this program.",
                    teacherName, selectedTeacher.getDepartment(), programCode);
            
            errorLabel.setText("Teacher department mismatch!");
            errorLabel.setForeground(ERROR_COLOR);
            
            JOptionPane.showMessageDialog(this,
                    departmentError,
                    "Department Compatibility Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // TEACHER ASSIGNMENT VALIDATION FOR UPDATE (Existing)
        if (teacherId > 0
                && isTeacherAlreadyAssigned(teacherId, yearLevel, programCode, selectedSubject.getSubjectId())) {
            String teacherConflictMessage = String.format(
                    "Teacher '%s' is already assigned!\n\n" +
                            "Program: %s\n" +
                            "Year Level: %s\n\n" +
                            "A teacher can only teach one subject per year level in the same program.",
                    teacherName, programCode, yearText);

            errorLabel.setText("Teacher already assigned to this year level!");
            errorLabel.setForeground(ERROR_COLOR);

            JOptionPane.showMessageDialog(this,
                    teacherConflictMessage,
                    "Teacher Conflict",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Update subject
            selectedSubject.setName(name);
            selectedSubject.setProgramCode(programCode);
            selectedSubject.setYearLevel(yearLevel);
            selectedSubject.setUnits(units);
            selectedSubject.setTeacherId(teacherId);

            // Update in database
            boolean success = subjectDAO.updateSubject(selectedSubject);

            if (success) {
                // SUCCESS NOTIFICATION FOR UPDATE
                String successMessage = String.format(
                        "Subject updated successfully!\n\n" +
                                "Subject: %s\n" +
                                "Program: %s\n" +
                                "Year Level: %s\n" +
                                "Units: %d\n" +
                                "Teacher: %s\n\n" +
                                "The changes have been saved to the database.",
                        name, programCode, yearText, units, teacherName);

                JOptionPane.showMessageDialog(this,
                        successMessage,
                        "Update Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                // Update table display
                int index = findSubjectIndex(selectedSubject.getSubjectId());
                if (index >= 0) {
                    String yearDisplay = getYearText(yearLevel);
                    tableModel.setValueAt(name, index, 1);
                    tableModel.setValueAt(programCode, index, 2);
                    tableModel.setValueAt(yearDisplay, index, 3);
                    tableModel.setValueAt(units + " Units", index, 4);
                    tableModel.setValueAt(teacherName, index, 5);
                }

                errorLabel.setText("✓ Subject '" + name + "' updated successfully!");
                errorLabel.setForeground(SUCCESS_COLOR);

                resetForm();
            } else {
                errorLabel.setText("Failed to update subject in database!");
                errorLabel.setForeground(ERROR_COLOR);
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            errorLabel.setForeground(ERROR_COLOR);
            e.printStackTrace();
        }
    }

    private boolean isDuplicateSubject(String name, String programCode, int yearLevel, int excludeSubjectId) {
        for (Subject subject : subjects) {
            // Skip the subject we're updating
            if (excludeSubjectId > 0 && subject.getSubjectId() == excludeSubjectId) {
                continue;
            }

            // Check for duplicate (case-insensitive name, exact program and year)
            if (subject.getName().equalsIgnoreCase(name.trim()) &&
                    subject.getProgramCode().equals(programCode) &&
                    subject.getYearLevel() == yearLevel) {
                return true;
            }
        }
        return false;
    }

    private void handleClearFilter() {
        programFilterComboBox.setSelectedIndex(0);
        yearFilterComboBox.setSelectedIndex(0);
        loadSubjectsIntoTable();
    }

    private int findSubjectIndex(int subjectId) {
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getSubjectId() == subjectId) {
                return i;
            }
        }
        return -1;
    }

    private void resetForm() {
        nameField.setText("");
        unitsField.setText("");
        programComboBox.setSelectedIndex(0);
        yearLevelComboBox.setSelectedIndex(0);
        teacherComboBox.setSelectedIndex(0);
        errorLabel.setText("");
        errorLabel.setForeground(ERROR_COLOR);
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);
        selectedSubject = null;
    }

    private void handleEditAction(int row) {
        String subjectIdStr = (String) tableModel.getValueAt(row, 0);
        int subjectId = Integer.parseInt(subjectIdStr.substring(3));

        for (Subject subject : subjects) {
            if (subject.getSubjectId() == subjectId) {
                selectedSubject = subject;
                break;
            }
        }

        if (selectedSubject != null) {
            nameField.setText(selectedSubject.getName());
            unitsField.setText(String.valueOf(selectedSubject.getUnits()));

            // Set program in combo box
            String programCode = selectedSubject.getProgramCode();
            for (int i = 0; i < programComboBox.getItemCount(); i++) {
                Program program = (Program) programComboBox.getItemAt(i);
                if (program.getProgramCode().equals(programCode)) {
                    programComboBox.setSelectedIndex(i);
                    break;
                }
            }

            // Set year level in combo box
            String yearText = getYearText(selectedSubject.getYearLevel());
            yearLevelComboBox.setSelectedItem(yearText);

            // Set teacher in combo box
            int teacherId = selectedSubject.getTeacherId();
            Teacher defaultTeacher = new Teacher(0, "No Teacher Assigned", "N/A", "N/A", "N/A");
            teacherComboBox.setSelectedItem(defaultTeacher);

            if (teacherId > 0) {
                for (int i = 0; i < teacherComboBox.getItemCount(); i++) {
                    Teacher teacher = (Teacher) teacherComboBox.getItemAt(i);
                    if (teacher.getTeacherId() == teacherId) {
                        teacherComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

            addButton.setEnabled(false);
            updateButton.setEnabled(true);
            cancelButton.setEnabled(true);

            // Show edit mode message
            errorLabel.setText("✓ Editing subject: " + selectedSubject.getName());
            errorLabel.setForeground(PRIMARY_COLOR);
        }
    }

    private void handleDeleteAction(int row) {
        String subjectIdStr = (String) tableModel.getValueAt(row, 0);
        int subjectId = Integer.parseInt(subjectIdStr.substring(3));
        String subjectName = (String) tableModel.getValueAt(row, 1);
        String programCode = (String) tableModel.getValueAt(row, 2);
        String yearLevel = (String) tableModel.getValueAt(row, 3);
        String teacherName = (String) tableModel.getValueAt(row, 5);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this subject?\n\n" +
                        "Subject: " + subjectName + "\n" +
                        "Program: " + programCode + "\n" +
                        "Year: " + yearLevel + "\n" +
                        "Teacher: " + teacherName + "\n" +
                        "ID: " + subjectIdStr + "\n\n" +
                        "⚠ WARNING: This action cannot be undone!\n" +
                        "Any associated student grades will also be removed.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Delete from database
                boolean success = subjectDAO.deleteSubject(subjectId);

                if (success) {
                    // Remove from local list
                    for (int i = 0; i < subjects.size(); i++) {
                        if (subjects.get(i).getSubjectId() == subjectId) {
                            subjects.remove(i);
                            break;
                        }
                    }

                    // Remove from table
                    tableModel.removeRow(row);

                    updateStats();

                    // SUCCESS NOTIFICATION FOR DELETE
                    JOptionPane.showMessageDialog(this,
                            "Subject deleted successfully!\n\n" +
                                    "Subject: " + subjectName + "\n" +
                                    "Program: " + programCode + "\n" +
                                    "Year: " + yearLevel + "\n" +
                                    "Teacher: " + teacherName + "\n\n" +
                                    "The subject has been permanently removed from the system.",
                            "Delete Successful",
                            JOptionPane.INFORMATION_MESSAGE);

                    resetForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete subject from database.\n" +
                                    "The subject might have related student grades or enrollments.",
                            "Delete Error",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error: " + e.getMessage(),
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Helper methods
    private String getYearText(int year) {
        switch (year) {
            case 1:
                return "1st Year";
            case 2:
                return "2nd Year";
            case 3:
                return "3rd Year";
            case 4:
                return "4th Year";
            default:
                return year + "th Year";
        }
    }

    private int getYearLevelFromText(String yearText) {
        switch (yearText) {
            case "1st Year":
                return 1;
            case "2nd Year":
                return 2;
            case "3rd Year":
                return 3;
            case "4th Year":
                return 4;
            default:
                return 1;
        }
    }

    // =============================================
    // INNER CLASSES
    // =============================================

    // Custom renderer for Actions column
    class ActionsRenderer extends DefaultTableCellRenderer {
        private JPanel panel;
        private JButton editBtn;
        private JButton deleteBtn;

        public ActionsRenderer() {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(Color.WHITE);

            editBtn = new JButton("Edit");
            deleteBtn = new JButton("Delete");

            styleTableButton(editBtn, new Color(59, 130, 246));
            styleTableButton(deleteBtn, new Color(239, 68, 68));

            editBtn.setFont(new Font("Arial", Font.BOLD, 11));
            deleteBtn.setFont(new Font("Arial", Font.BOLD, 11));

            editBtn.setPreferredSize(new Dimension(70, 30));
            deleteBtn.setPreferredSize(new Dimension(80, 30));

            // Make buttons non-functional in renderer
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);

            panel.add(editBtn);
            panel.add(deleteBtn);
        }

        private void styleTableButton(JButton button, Color color) {
            button.setBackground(color);
            button.setForeground(Color.WHITE); // Ensure white text
            button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(false);

            // CRITICAL: Override UI to force white text
            button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
                    AbstractButton b = (AbstractButton) c;
                    ButtonModel model = b.getModel();

                    // Always paint with white text
                    g.setColor(Color.WHITE);

                    FontMetrics fm = g.getFontMetrics();
                    int textX = textRect.x + (textRect.width - fm.stringWidth(text)) / 2;
                    int textY = textRect.y + fm.getAscent() + (textRect.height - fm.getHeight()) / 2;
                    g.drawString(text, textX, textY);
                }
            });
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                panel.setBackground(new Color(241, 245, 249));
            } else {
                panel.setBackground(Color.WHITE);
            }

            return panel;
        }
    }

    // Custom editor for Actions column
    class ActionsEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton editBtn;
        private JButton deleteBtn;
        private int editingRow = -1;

        public ActionsEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setBackground(Color.WHITE);

            editBtn = new JButton("✏️ Edit");
            deleteBtn = new JButton("🗑️ Delete");

            styleTableButton(editBtn, new Color(59, 130, 246));
            styleTableButton(deleteBtn, new Color(239, 68, 68));

            editBtn.setFont(new Font("Arial", Font.BOLD, 11));
            deleteBtn.setFont(new Font("Arial", Font.BOLD, 11));

            editBtn.setPreferredSize(new Dimension(70, 30));
            deleteBtn.setPreferredSize(new Dimension(80, 30));

            panel.add(editBtn);
            panel.add(deleteBtn);

            editBtn.addActionListener(e -> {
                if (editingRow >= 0) {
                    handleEditAction(editingRow);
                }
                stopCellEditing();
            });

            deleteBtn.addActionListener(e -> {
                if (editingRow >= 0) {
                    handleDeleteAction(editingRow);
                }
                stopCellEditing();
            });
        }

        private void styleTableButton(JButton button, Color color) {
            button.setBackground(color);
            button.setForeground(Color.WHITE); // Ensure white text
            button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(false);

            // CRITICAL: Override UI to force white text
            button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                @Override
                protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
                    AbstractButton b = (AbstractButton) c;
                    // Always paint with white text
                    g.setColor(Color.WHITE);

                    FontMetrics fm = g.getFontMetrics();
                    int textX = textRect.x + (textRect.width - fm.stringWidth(text)) / 2;
                    int textY = textRect.y + fm.getAscent() + (textRect.height - fm.getHeight()) / 2;
                    g.drawString(text, textX, textY);
                }
            });

            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(color.darker());
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(color);
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.editingRow = row;

            if (isSelected) {
                panel.setBackground(new Color(241, 245, 249));
            } else {
                panel.setBackground(Color.WHITE);
            }

            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}