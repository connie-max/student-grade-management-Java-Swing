package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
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

import dao.TeacherDAO;
import model.Teacher;

public class TeachersPanel extends JPanel {

    private ArrayList<Teacher> teachers;
    private Teacher selectedTeacher;
    private TeacherDAO teacherDAO;

    private JTextField searchField;
    private JTextField nameField;
    private JComboBox<String> departmentComboBox;
    private JTextField emailField;
    private JTextField phoneField;
    private JLabel errorLabel;

    private JButton searchButton;
    private JButton listAllButton;
    private JButton addButton;
    private JButton updateButton;
    private JButton cancelButton;

    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    private JPanel formPanel;
    private JPanel searchPanel;
    private JPanel statsPanel;

    // CONSTRUCTOR
    public TeachersPanel() {
        this.teacherDAO = new TeacherDAO();
        this.teachers = new ArrayList<>();

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        initHeader();
        initStatsSection();
        initSearchSection();
        initTable();
        initForm();
        setupLayout();
        loadTeachersFromDatabase();
    }

    private void loadTeachersFromDatabase() {
        try {
            teachers.clear();
            List<Teacher> teacherList = teacherDAO.getAllTeachers();
            teachers.addAll(teacherList);
            loadTeachersIntoTable();
            updateStats();
        } catch (Exception e) {
            System.err.println("Error loading teachers: " + e.getMessage());
            loadSampleTeachers();
        }
    }

    private void loadSampleTeachers() {
        teachers.clear();
        teachers.add(new Teacher(1, "Dr. John Smith", "BSIT", "john.smith@university.edu", "09123456789"));
        teachers.add(new Teacher(2, "Prof. Maria Garcia", "BSIT", "maria.garcia@university.edu", "09234567890"));
        teachers.add(new Teacher(3, "Dr. Robert Chen", "BSIT", "robert.chen@university.edu", "09345678901"));
        teachers.add(new Teacher(4, "Prof. Sarah Johnson", "BSIT", "sarah.johnson@university.edu", "09456789012"));
        teachers.add(new Teacher(5, "Dr. David Wilson", "BSBA", "david.wilson@university.edu", "09567890123"));
        teachers.add(new Teacher(6, "Prof. Emily Davis", "BSBA", "emily.davis@university.edu", "09678901234"));

        loadTeachersIntoTable();
        updateStats();
    }

    private void updateStats() {
        if (statsPanel != null && statsPanel.getComponentCount() > 0) {
            int totalTeachers = teachers.size();
            long uniqueDepts = teachers.stream()
                    .map(Teacher::getDepartment)
                    .distinct()
                    .count();
            long activeTeachers = teachers.stream()
                    .filter(t -> "Active".equals(t.getStatus()))
                    .count();

            updateStatsCard(0, String.valueOf(totalTeachers));
            updateStatsCard(1, String.valueOf(uniqueDepts));
            updateStatsCard(2, String.valueOf(activeTeachers));
        }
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
                            for (int i = 0; i < innerComponents.length; i++) {
                                if (innerComponents[i] instanceof JLabel) {
                                    JLabel label = (JLabel) innerComponents[i];
                                    if (i == 1 || label.getFont().getSize() > 20) {
                                        label.setText(value);
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating stats card: " + e.getMessage());
        }
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("Teacher Management");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("View and manage all teacher records");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
    }

    private void initStatsSection() {
        statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBackground(new Color(248, 250, 252));
        statsPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JPanel totalTeachersCard = createStatsCard("Total Teachers", "0", "Registered in system", new Color(59, 130, 246));
        JPanel departmentsCard = createStatsCard("Departments", "0", "Active departments", new Color(16, 185, 129));
        JPanel activeCard = createStatsCard("Active Teachers", "0", "Currently teaching", new Color(245, 158, 11));

        statsPanel.add(totalTeachersCard);
        statsPanel.add(departmentsCard);
        statsPanel.add(activeCard);
    }

    private JPanel createStatsCard(String title, String value, String description, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(100, 116, 139));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(new Color(148, 163, 184));
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel content = new JPanel();
        content.setLayout(new BorderLayout(10, 10));
        content.setBackground(Color.WHITE);
        content.add(titleLabel, BorderLayout.NORTH);
        content.add(valueLabel, BorderLayout.CENTER);
        content.add(descLabel, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void initSearchSection() {
        searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(new Color(248, 250, 252));
        searchPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JPanel searchContent = new JPanel(new BorderLayout());
        searchContent.setBackground(new Color(248, 250, 252));

        JLabel subtitle = new JLabel("Search teachers by name, department, or email...");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputPanel.setBackground(new Color(248, 250, 252));

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        searchField.setPreferredSize(new Dimension(300, 40));

        searchButton = new JButton("Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 14));
        styleButton(searchButton, new Color(59, 130, 246), Color.WHITE);

        listAllButton = new JButton("List All Teachers");
        listAllButton.setFont(new Font("Arial", Font.PLAIN, 14));
        styleButton(listAllButton, new Color(100, 116, 139), Color.WHITE);

        inputPanel.add(searchField);
        inputPanel.add(searchButton);
        inputPanel.add(listAllButton);

        searchContent.add(subtitle, BorderLayout.NORTH);
        searchContent.add(inputPanel, BorderLayout.CENTER);
        searchPanel.add(searchContent, BorderLayout.CENTER);

        searchButton.addActionListener(e -> handleSearch());
        listAllButton.addActionListener(e -> handleListAll());
    }

    private void initForm() {
        formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);

        JLabel formTitle = new JLabel("Add/Edit Teacher");
        formTitle.setFont(new Font("Arial", Font.BOLD, 18));
        formTitle.setForeground(new Color(30, 41, 59));
        formTitle.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel formSubtitle = new JLabel("Add or edit teacher details");
        formSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        formSubtitle.setForeground(new Color(100, 116, 139));
        formSubtitle.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        fieldsPanel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(20);
        styleTextField(nameField);
        gbc.gridy++;
        gbc.weightx = 1.0;
        fieldsPanel.add(nameField, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Department:"), gbc);
        departmentComboBox = new JComboBox<>(new String[]{"Select Department", "BSIT", "BSBA"});
        departmentComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        departmentComboBox.setBackground(Color.WHITE);
        departmentComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        departmentComboBox.setPreferredSize(new Dimension(200, 40));
        gbc.gridy++;
        gbc.weightx = 1.0;
        fieldsPanel.add(departmentComboBox, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20);
        styleTextField(emailField);
        gbc.gridy++;
        gbc.weightx = 1.0;
        fieldsPanel.add(emailField, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
        fieldsPanel.add(new JLabel("Phone:"), gbc);
        phoneField = new JTextField(20);
        styleTextField(phoneField);
        gbc.gridy++;
        gbc.weightx = 1.0;
        fieldsPanel.add(phoneField, gbc);

        errorLabel = new JLabel();
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(239, 68, 68));
        gbc.gridy++;
        gbc.gridwidth = 2;
        fieldsPanel.add(errorLabel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);

        addButton = new JButton("Add Teacher");
        updateButton = new JButton("Update");
        cancelButton = new JButton("Cancel");

        styleButton(addButton, new Color(59, 130, 246), Color.WHITE);
        styleButton(updateButton, new Color(16, 185, 129), Color.WHITE);
        styleButton(cancelButton, new Color(239, 68, 68), Color.WHITE);

        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);
        gbc.gridy++;
        fieldsPanel.add(buttonPanel, gbc);

        gbc.gridy++;
        gbc.weighty = 1.0;
        fieldsPanel.add(new JPanel(), gbc);

        JPanel formContent = new JPanel(new BorderLayout(10, 10));
        formContent.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(formTitle, BorderLayout.NORTH);
        titlePanel.add(formSubtitle, BorderLayout.SOUTH);

        formContent.add(titlePanel, BorderLayout.NORTH);
        formContent.add(fieldsPanel, BorderLayout.CENTER);

        formPanel.add(formContent, BorderLayout.CENTER);

        addButton.addActionListener(e -> handleAddTeacher());
        updateButton.addActionListener(e -> handleUpdateTeacher());
        cancelButton.addActionListener(e -> resetForm());
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    private void initTable() {
        String[] columns = { "Teacher ID", "Name", "Department", "Email", "Phone", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) {
                    return Integer.class;
                }
                return Object.class;
            }
        };

        teacherTable = new JTable(tableModel);
        teacherTable.setRowHeight(40);
        teacherTable.setFont(new Font("Arial", Font.PLAIN, 13));
        teacherTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        teacherTable.getTableHeader().setBackground(new Color(241, 245, 249));
        teacherTable.getTableHeader().setForeground(new Color(30, 41, 59));
        teacherTable.setShowGrid(true);
        teacherTable.setGridColor(new Color(226, 232, 240));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        teacherTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        teacherTable.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);
        teacherTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        teacherTable.getColumnModel().getColumn(3).setCellRenderer(leftRenderer);
        teacherTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        
        teacherTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        teacherTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox()));

        teacherTable.getColumnModel().getColumn(5).setPreferredWidth(180);
        teacherTable.getColumnModel().getColumn(5).setMinWidth(170);
        teacherTable.getColumnModel().getColumn(5).setMaxWidth(200);

        tableScrollPane = new JScrollPane(teacherTable);
        tableScrollPane.setBorder(null);
    }

    private void loadTeachersIntoTable() {
        tableModel.setRowCount(0);
        for (Teacher teacher : teachers) {
            tableModel.addRow(new Object[] {
                    "T" + String.format("%03d", teacher.getTeacherId()),
                    teacher.getName(),
                    teacher.getDepartment(),
                    teacher.getEmail(),
                    teacher.getPhone(),
                    teacher.getTeacherId()
            });
        }
    }

    private void setupLayout() {
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(new Color(248, 250, 252));
        mainContent.setBorder(new EmptyBorder(0, 0, 20, 0));

        mainContent.add(statsPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(248, 250, 252));
        centerPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        JPanel tableFormPanel = new JPanel(new BorderLayout(20, 0));
        tableFormPanel.setBackground(new Color(248, 250, 252));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(248, 250, 252));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(new Color(248, 250, 252));
        tableWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        tableWrapper.add(tablePanel, BorderLayout.CENTER);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(248, 250, 252));
        formWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        formWrapper.add(formPanel, BorderLayout.CENTER);

        tableFormPanel.add(tableWrapper, BorderLayout.CENTER);
        tableFormPanel.add(formWrapper, BorderLayout.EAST);

        centerPanel.add(tableFormPanel, BorderLayout.CENTER);
        mainContent.add(centerPanel, BorderLayout.CENTER);

        JScrollPane mainScrollPane = new JScrollPane(mainContent);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(mainScrollPane, BorderLayout.CENTER);
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorderPainted(false);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                }
            }
        });
    }

    private void handleAddTeacher() {
        String name = nameField.getText().trim();
        String department = (String) departmentComboBox.getSelectedItem();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || department.isEmpty() || email.isEmpty() || department.equals("Select Department")) {
            errorLabel.setText("Name, department, and email are required!");
            return;
        }

        if (teacherDAO.isEmailExists(email, 0)) {
            errorLabel.setText("Email already exists! Please use a different email.");
            return;
        }

        try {
            Teacher newTeacher = new Teacher(0, name, department, email, phone);
            boolean success = teacherDAO.addTeacher(newTeacher);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Teacher added successfully!\n\n" +
                        "Name: " + name + "\n" +
                        "Department: " + department + "\n" +
                        "Email: " + email,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                loadTeachersFromDatabase();
                resetForm();
            } else {
                errorLabel.setText("Failed to save teacher to database!");
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleUpdateTeacher() {
        if (selectedTeacher == null) return;

        String name = nameField.getText().trim();
        String department = (String) departmentComboBox.getSelectedItem();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || department.isEmpty() || email.isEmpty() || department.equals("Select Department")) {
            errorLabel.setText("Name, department, and email are required!");
            return;
        }

        if (!email.equals(selectedTeacher.getEmail()) &&
                teacherDAO.isEmailExists(email, selectedTeacher.getTeacherId())) {
            errorLabel.setText("Email already exists! Please use a different email.");
            return;
        }

        try {
            selectedTeacher.setName(name);
            selectedTeacher.setDepartment(department);
            selectedTeacher.setEmail(email);
            selectedTeacher.setPhone(phone);

            boolean success = teacherDAO.updateTeacher(selectedTeacher);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Teacher updated successfully!\n\n" +
                        "Name: " + name + "\n" +
                        "Department: " + department,
                        "Update Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                loadTeachersFromDatabase();
                resetForm();
            } else {
                errorLabel.setText("Failed to update teacher in database!");
            }

        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleSearch() {
        String searchTerm = searchField.getText().trim().toLowerCase();

        if (searchTerm.isEmpty()) {
            loadTeachersFromDatabase();
            return;
        }

        tableModel.setRowCount(0);
        for (Teacher teacher : teachers) {
            if (teacher.getName().toLowerCase().contains(searchTerm) ||
                    teacher.getDepartment().toLowerCase().contains(searchTerm) ||
                    teacher.getEmail().toLowerCase().contains(searchTerm)) {

                tableModel.addRow(new Object[] {
                        "T" + String.format("%03d", teacher.getTeacherId()),
                        teacher.getName(),
                        teacher.getDepartment(),
                        teacher.getEmail(),
                        teacher.getPhone(),
                        teacher.getTeacherId()
                });
            }
        }
    }

    private void handleListAll() {
        searchField.setText("");
        loadTeachersFromDatabase();
    }

    private void resetForm() {
        nameField.setText("");
        departmentComboBox.setSelectedIndex(0);
        emailField.setText("");
        phoneField.setText("");
        errorLabel.setText("");
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);
        selectedTeacher = null;
    }

    // Custom Button Renderer - HORIZONTAL BUTTONS
    private class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton editBtn;
        private JButton deleteBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
            setBackground(Color.WHITE);
            setOpaque(true);

            editBtn = createTableButton("✏️ Edit", new Color(59, 130, 246));
            deleteBtn = createTableButton("🗑️ Delete", new Color(239, 68, 68));

            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);

            add(editBtn);
            add(deleteBtn);
        }

        private JButton createTableButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground(color);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(true);
            button.setPreferredSize(new Dimension(
                    text.contains("Edit") ? 75 : 85, 30));

            return button;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            if (isSelected) {
                setBackground(new Color(241, 245, 249));
            } else {
                setBackground(Color.WHITE);
            }
            
            return this;
        }
    }

    // Button Editor - HORIZONTAL BUTTONS
    private class ButtonEditor extends javax.swing.DefaultCellEditor {
        private JPanel panel;
        private JButton editBtn;
        private JButton deleteBtn;
        private int editingRow;
        private int teacherId;
        private boolean editing;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
            panel.setBackground(Color.WHITE);
            panel.setOpaque(true);

            editBtn = createTableButton("✏️ Edit", new Color(59, 130, 246));
            deleteBtn = createTableButton("🗑️ Delete", new Color(239, 68, 68));

            editBtn.setPreferredSize(new Dimension(75, 30));
            deleteBtn.setPreferredSize(new Dimension(85, 30));

            panel.add(editBtn);
            panel.add(deleteBtn);

            editBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    editing = true;
                    if (teacherId > 0) {
                        handleEditButtonClick(teacherId);
                    }
                    stopCellEditing();
                }
            });

            deleteBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    editing = true;
                    if (teacherId > 0) {
                        handleDeleteButtonClick(teacherId);
                    }
                    stopCellEditing();
                }
            });
        }

        private JButton createTableButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground(color);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(true);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent evt) {
                    if (button.isEnabled()) {
                        button.setBackground(color.brighter());
                        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    }
                }

                @Override
                public void mouseExited(MouseEvent evt) {
                    if (button.isEnabled()) {
                        button.setBackground(color);
                        button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    }
                }
            });

            return button;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.editingRow = row;
            this.teacherId = (value instanceof Integer) ? (Integer) value : -1;
            this.editing = false;
            
            if (isSelected) {
                panel.setBackground(new Color(240, 249, 255));
            } else {
                panel.setBackground(Color.WHITE);
            }
            
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            // Return the teacher ID, not empty string
            return teacherId;
        }

        @Override
        public boolean stopCellEditing() {
            panel.setBackground(Color.WHITE);
            
            // Only stop editing if we actually performed an action
            if (editing) {
                return super.stopCellEditing();
            }
            return true;
        }

        @Override
        public void cancelCellEditing() {
            panel.setBackground(Color.WHITE);
            super.cancelCellEditing();
        }
    }

    // Handle Edit button click
    private void handleEditButtonClick(int teacherId) {
        for (Teacher teacher : teachers) {
            if (teacher.getTeacherId() == teacherId) {
                selectedTeacher = teacher;
                break;
            }
        }

        if (selectedTeacher != null) {
            nameField.setText(selectedTeacher.getName());
            
            // Set department combo box
            String dept = selectedTeacher.getDepartment();
            boolean found = false;
            for (int i = 0; i < departmentComboBox.getItemCount(); i++) {
                if (departmentComboBox.getItemAt(i).equals(dept)) {
                    departmentComboBox.setSelectedIndex(i);
                    found = true;
                    break;
                }
            }
            // If department not in combo box, add it and select
            if (!found && dept != null && !dept.isEmpty()) {
                departmentComboBox.addItem(dept);
                departmentComboBox.setSelectedItem(dept);
            }
            
            emailField.setText(selectedTeacher.getEmail());
            phoneField.setText(selectedTeacher.getPhone());

            addButton.setEnabled(false);
            updateButton.setEnabled(true);
            cancelButton.setEnabled(true);

            errorLabel.setText("Editing: " + selectedTeacher.getName());
            errorLabel.setForeground(new Color(59, 130, 246));
        }
    }

    // Handle Delete button click
    private void handleDeleteButtonClick(int teacherId) {
        Teacher teacherToDelete = null;
        for (Teacher teacher : teachers) {
            if (teacher.getTeacherId() == teacherId) {
                teacherToDelete = teacher;
                break;
            }
        }

        if (teacherToDelete == null) return;

        String teacherIdStr = "T" + String.format("%03d", teacherId);
        String teacherName = teacherToDelete.getName();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this teacher?\n\n" +
                "Teacher: " + teacherName + "\n" +
                "ID: " + teacherIdStr + "\n\n" +
                "Note: Teacher will be marked as inactive.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = teacherDAO.deleteTeacher(teacherId);

                if (success) {
                    loadTeachersFromDatabase();
                    resetForm();

                    JOptionPane.showMessageDialog(this,
                            "Teacher marked as inactive!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to delete teacher from database!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}