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
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;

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
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import dao.ProgramDAO;
import dao.StudentDAO;
import model.Program;
import model.Student;

public class StudentsPanel extends JPanel {

    private ArrayList<Student> students;
    private Student selectedStudent;

    private JTextField searchField;
    private JTextField nameField;
    private JComboBox<Program> programComboBox;
    private JComboBox<Integer> yearComboBox;
    private JLabel errorLabel;

    private JButton searchButton;
    private JButton listAllButton;
    private JButton addButton;
    private JButton updateButton;
    private JButton cancelButton;

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    private JPanel formPanel;
    private JPanel searchPanel;

    private StudentDAO studentDAO;
    private ProgramDAO programDAO;

    // Color Theme
    private static final Color MAIN_BG = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(59, 130, 246);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private static final Color ERROR_COLOR = new Color(239, 68, 68);
    private static final Color TABLE_HEADER_BG = new Color(241, 245, 249);
    private static final Color EDIT_BTN_COLOR = new Color(59, 130, 246);
    private static final Color DELETE_BTN_COLOR = new Color(239, 68, 68);
    private static final Color CANCEL_BTN_COLOR = new Color(239, 68, 68);
    private static final Color UPDATE_BTN_COLOR = new Color(16, 185, 129);

    // Fonts
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font SUBTITLE_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Arial", Font.PLAIN, 13);
    private static final Font TABLE_HEADER_FONT = new Font("Arial", Font.BOLD, 13);
    private static final Font SMALL_BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);

    public StudentsPanel(ArrayList<Student> students) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.students = students;
        this.studentDAO = new StudentDAO();
        this.programDAO = new ProgramDAO();

        setLayout(new BorderLayout(0, 0));
        setBackground(MAIN_BG);

        initSearchSection();
        initForm();
        initTable();
        setupLayout();
    }

    private void initSearchSection() {
        searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(MAIN_BG);
        searchPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(MAIN_BG);

        JLabel title = new JLabel("Search Students");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Search by name, student ID, or program...");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(TEXT_SECONDARY);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(subtitle, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputPanel.setBackground(MAIN_BG);

        searchField = new JTextField();
        searchField.setFont(FIELD_FONT);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setBackground(CARD_BG);
        searchField.setCaretColor(TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        searchField.setPreferredSize(new Dimension(300, 40));

        searchField.setText("Search students...");
        searchField.setForeground(TEXT_SECONDARY);
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals("Search students...")) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search students...");
                    searchField.setForeground(TEXT_SECONDARY);
                }
            }
        });

        searchButton = createMainButton("Search", ACCENT_COLOR, BUTTON_FONT);
        listAllButton = createMainButton("List All Students", ACCENT_COLOR, new Font("Arial", Font.PLAIN, 14));

        inputPanel.add(searchField);
        inputPanel.add(searchButton);
        inputPanel.add(listAllButton);

        topPanel.add(inputPanel, BorderLayout.SOUTH);

        JLabel description = new JLabel("Student Records - View and manage all student records");
        description.setFont(SUBTITLE_FONT);
        description.setForeground(TEXT_SECONDARY);
        description.setBorder(new EmptyBorder(15, 0, 0, 0));

        searchPanel.add(topPanel, BorderLayout.NORTH);
        searchPanel.add(description, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> handleSearch());
        listAllButton.addActionListener(e -> handleListAll());
        searchField.addActionListener(e -> handleSearch());
    }

    private JButton createMainButton(String text, Color color, Font font) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(color.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void initForm() {
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        formPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JLabel formTitle = new JLabel("Add/Edit Student");
        formTitle.setFont(new Font("Arial", Font.BOLD, 16));
        formTitle.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(formTitle, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(LABEL_FONT);
        nameLabel.setForeground(TEXT_PRIMARY);
        formPanel.add(nameLabel, gbc);

        nameField = new JTextField(20);
        nameField.setFont(FIELD_FONT);
        nameField.setForeground(TEXT_PRIMARY);
        nameField.setBackground(CARD_BG);
        nameField.setCaretColor(TEXT_PRIMARY);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        JLabel programLabel = new JLabel("Program:");
        programLabel.setFont(LABEL_FONT);
        programLabel.setForeground(TEXT_PRIMARY);
        formPanel.add(programLabel, gbc);

        programComboBox = new JComboBox<>();
        programComboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        programComboBox.setForeground(TEXT_PRIMARY);
        programComboBox.setBackground(CARD_BG);
        programComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        programComboBox.setPreferredSize(new Dimension(200, 40));

        loadProgramsIntoComboBox();

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(programComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        JLabel yearLabel = new JLabel("Year Level:");
        yearLabel.setFont(LABEL_FONT);
        yearLabel.setForeground(TEXT_PRIMARY);
        formPanel.add(yearLabel, gbc);

        yearComboBox = new JComboBox<>();
        yearComboBox.setFont(FIELD_FONT);
        yearComboBox.setForeground(TEXT_PRIMARY);
        yearComboBox.setBackground(CARD_BG);
        yearComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        yearComboBox.setPreferredSize(new Dimension(200, 40));

        yearComboBox.addItem(1);
        yearComboBox.addItem(2);
        yearComboBox.addItem(3);
        yearComboBox.addItem(4);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(yearComboBox, gbc);

        errorLabel = new JLabel();
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(errorLabel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(CARD_BG);

        addButton = new JButton("Add Student");
        updateButton = new JButton("Update");
        cancelButton = new JButton("Cancel");

        styleFormButton(addButton, ACCENT_COLOR);
        styleFormButton(updateButton, UPDATE_BTN_COLOR);
        styleFormButton(cancelButton, CANCEL_BTN_COLOR);

        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);

        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        gbc.gridy++;
        gbc.weighty = 1.0;
        formPanel.add(new JPanel(), gbc);

        addButton.addActionListener(e -> handleAddStudent());
        updateButton.addActionListener(e -> handleUpdateStudent());
        cancelButton.addActionListener(e -> resetForm());
    }

    private void styleFormButton(JButton button, Color bgColor) {
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                    button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
        });
    }

    private void loadProgramsIntoComboBox() {
        try {
            programComboBox.removeAllItems();

            Program defaultProgram = new Program(0, "Select Program", "");
            programComboBox.addItem(defaultProgram);

            java.util.List<Program> programs = programDAO.getAllPrograms();

            if (programs != null && !programs.isEmpty()) {
                for (Program program : programs) {
                    String programCode = program.getProgramCode().toUpperCase();

                    if (programCode.equals("BSIT") || programCode.equals("BSBA")) {
                        programComboBox.addItem(program);
                    }
                }

                boolean hasBSIT = false, hasBSBA = false;
                for (int i = 0; i < programComboBox.getItemCount(); i++) {
                    Program p = programComboBox.getItemAt(i);
                    if (p.getProgramCode().equals("BSIT"))
                        hasBSIT = true;
                    if (p.getProgramCode().equals("BSBA"))
                        hasBSBA = true;
                }

                if (!hasBSIT) {
                    Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                    programComboBox.addItem(bsit);
                }

                if (!hasBSBA) {
                    Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");
                    programComboBox.addItem(bsba);
                }
            } else {
                Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
                Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

                programComboBox.addItem(bsit);
                programComboBox.addItem(bsba);
            }

        } catch (Exception e) {
            programComboBox.removeAllItems();

            Program defaultProgram = new Program(0, "Select Program", "");
            Program bsit = new Program(1, "BSIT", "Bachelor of Science in Information Technology");
            Program bsba = new Program(2, "BSBA", "Bachelor of Science in Business Administration");

            programComboBox.addItem(defaultProgram);
            programComboBox.addItem(bsit);
            programComboBox.addItem(bsba);
        }

        programComboBox.setSelectedIndex(0);
    }

    private void initTable() {
        String[] columns = { "Student ID", "Name", "Course", "Year Level", "Actions" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(42);
        studentTable.setFont(TABLE_FONT);
        studentTable.setForeground(TEXT_PRIMARY);
        studentTable.setBackground(CARD_BG);
        studentTable.setGridColor(new Color(226, 232, 240));
        studentTable.setIntercellSpacing(new Dimension(0, 0));

        studentTable.getTableHeader().setFont(TABLE_HEADER_FONT);
        studentTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        studentTable.getTableHeader().setForeground(TEXT_PRIMARY);

        studentTable.setSelectionBackground(new Color(241, 245, 249));
        studentTable.setSelectionForeground(TEXT_PRIMARY);

        studentTable.getColumnModel().getColumn(4).setPreferredWidth(180);
        studentTable.getColumnModel().getColumn(4).setMinWidth(170);
        studentTable.getColumnModel().getColumn(4).setMaxWidth(200);
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setForeground(TEXT_PRIMARY);
        centerRenderer.setBackground(CARD_BG);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        leftRenderer.setForeground(TEXT_PRIMARY);
        leftRenderer.setBackground(CARD_BG);

        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            if (i == 1) {
                studentTable.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
            } else {
                studentTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        studentTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        studentTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));

        loadStudentsIntoTable();

        tableScrollPane = new JScrollPane(studentTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        tableScrollPane.getViewport().setBackground(CARD_BG);
    }

    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton editBtn;
        private JButton deleteBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
            setBackground(CARD_BG);
            setOpaque(true);

            editBtn = createTableButton("✏️ Edit", EDIT_BTN_COLOR);
            deleteBtn = createTableButton("🗑️ Delete", DELETE_BTN_COLOR);

            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);

            add(editBtn);
            add(deleteBtn);
        }

        private JButton createTableButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(SMALL_BUTTON_FONT);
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
                setBackground(CARD_BG);
            }

            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton editBtn;
        private JButton deleteBtn;
        private int editingRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
            panel.setBackground(CARD_BG);
            panel.setOpaque(true);

            editBtn = createTableButton("✏️ Edit", EDIT_BTN_COLOR);
            deleteBtn = createTableButton("🗑️ Delete", DELETE_BTN_COLOR);

            editBtn.setPreferredSize(new Dimension(75, 30));
            deleteBtn.setPreferredSize(new Dimension(85, 30));

            panel.add(editBtn);
            panel.add(deleteBtn);

            editBtn.addActionListener(e -> handleEditAction());
            deleteBtn.addActionListener(e -> handleDeleteAction());
        }

        private JButton createTableButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(SMALL_BUTTON_FONT);
            button.setForeground(Color.WHITE);
            button.setBackground(color);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(true);

            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (button.isEnabled()) {
                        button.setBackground(color.brighter());
                        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (button.isEnabled()) {
                        button.setBackground(color);
                        button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    }
                }
            });

            return button;
        }

        private void handleEditAction() {
            try {
                if (editingRow >= 0 && editingRow < tableModel.getRowCount()) {
                    String studentIdStr = (String) tableModel.getValueAt(editingRow, 0);
                    int studentId;

                    if (studentIdStr.startsWith("S")) {
                        studentId = Integer.parseInt(studentIdStr.substring(1));
                    } else {
                        studentId = Integer.parseInt(studentIdStr);
                    }

                    Student foundStudent = null;
                    for (Student student : students) {
                        if (student.getStudentId() == studentId) {
                            foundStudent = student;
                            break;
                        }
                    }

                    if (foundStudent != null) {
                        selectedStudent = foundStudent;
                        nameField.setText(selectedStudent.getName());

                        yearComboBox.setSelectedItem(selectedStudent.getYearLevel());

                        int programId = selectedStudent.getProgramId();
                        for (int i = 0; i < programComboBox.getItemCount(); i++) {
                            Program program = (Program) programComboBox.getItemAt(i);
                            if (program.getProgramId() == programId) {
                                programComboBox.setSelectedIndex(i);
                                break;
                            }
                        }

                        addButton.setEnabled(false);
                        updateButton.setEnabled(true);
                        cancelButton.setEnabled(true);

                        formPanel.scrollRectToVisible(
                                new Rectangle(0, 0, formPanel.getWidth(), formPanel.getHeight()));
                    }
                }

                stopCellEditing();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(StudentsPanel.this,
                        "Error loading student data: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                stopCellEditing();
            }
        }

        private void handleDeleteAction() {
            try {
                int rowToDelete = editingRow;
                stopCellEditing();

                if (rowToDelete >= 0 && rowToDelete < tableModel.getRowCount()) {
                    String studentIdStr = (String) tableModel.getValueAt(rowToDelete, 0);
                    String studentName = (String) tableModel.getValueAt(rowToDelete, 1);

                    int studentId;
                    try {
                        if (studentIdStr.startsWith("S")) {
                            studentId = Integer.parseInt(studentIdStr.substring(1));
                        } else {
                            studentId = Integer.parseInt(studentIdStr);
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(StudentsPanel.this,
                                "Invalid student ID format: " + studentIdStr,
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    int confirm = JOptionPane.showConfirmDialog(
                            StudentsPanel.this,
                            "Are you sure you want to delete student?\n\n" +
                                    "Student: " + studentName + " (ID: " + studentIdStr + ")\n" +
                                    "This action cannot be undone!",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean success = studentDAO.deleteStudent(studentId);

                        if (success) {
                            students.removeIf(s -> s.getStudentId() == studentId);
                            loadStudentsIntoTable();

                            JOptionPane.showMessageDialog(StudentsPanel.this,
                                    "Student '" + studentName + "' deleted successfully!",
                                    "Success",
                                    JOptionPane.INFORMATION_MESSAGE);

                            resetForm();
                            StudentsPanel.this.revalidate();
                            StudentsPanel.this.repaint();
                        } else {
                            JOptionPane.showMessageDialog(StudentsPanel.this,
                                    "Failed to delete student from database.\n" +
                                            "The student might have related records (grades, enrollments, etc.).",
                                    "Delete Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }

            } catch (Exception ex) {
                System.err.println("ERROR in handleDeleteAction: " + ex.getMessage());
                ex.printStackTrace();

                JOptionPane.showMessageDialog(StudentsPanel.this,
                        "Error deleting student: " + ex.getMessage(),
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.editingRow = row;
            panel.setBackground(new Color(240, 249, 255));
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }

        @Override
        public boolean stopCellEditing() {
            panel.setBackground(CARD_BG);
            return super.stopCellEditing();
        }

        @Override
        public void cancelCellEditing() {
            panel.setBackground(CARD_BG);
            super.cancelCellEditing();
        }
    }

    private void loadStudentsIntoTable() {
        try {
            tableModel.setRowCount(0);
            students.clear();

            java.util.List<Student> studentList = studentDAO.getAllStudents();

            for (Student student : studentList) {
                students.add(student);

                String yearText = getYearText(student.getYearLevel());
                tableModel.addRow(new Object[] {
                        "S" + String.format("%03d", student.getStudentId()),
                        student.getName(),
                        student.getCourse(),
                        yearText,
                        ""
                });
            }

        } catch (Exception e) {
            System.err.println("ERROR loading students: " + e.getMessage());
            e.printStackTrace();

            errorLabel.setText("Error loading students: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error loading students: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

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
            case 5:
                return "5th Year";
            default:
                return year + "th Year";
        }
    }

    private void setupLayout() {
        add(searchPanel, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(20, 0));
        mainContent.setBackground(MAIN_BG);
        mainContent.setBorder(new EmptyBorder(0, 20, 20, 20));

        mainContent.add(tableScrollPane, BorderLayout.CENTER);
        mainContent.add(formPanel, BorderLayout.EAST);

        add(mainContent, BorderLayout.CENTER);
    }

    private void handleAddStudent() {
        String name = nameField.getText().trim();

        Program selectedProgram = (Program) programComboBox.getSelectedItem();
        if (selectedProgram == null || selectedProgram.getProgramId() == 0) {
            showError("Please select a program!");
            return;
        }
        int programId = selectedProgram.getProgramId();
        String programCode = selectedProgram.getProgramCode();

        Integer selectedYear = (Integer) yearComboBox.getSelectedItem();
        if (selectedYear == null) {
            showError("Please select a year level!");
            return;
        }
        int year = selectedYear;

        if (name.isEmpty()) {
            showError("All fields are required!");
            return;
        }

        // STRICT VALIDATION: No duplicate names allowed
        if (isDuplicateStudentName(name)) {
            showError("A student with the name \"" + name + "\" already exists!");
            JOptionPane.showMessageDialog(this,
                    "Cannot add student: \"" + name + "\"\n\n" +
                            "A student with this name already exists in the system.\n" +
                            "Student names must be unique to avoid confusion.",
                    "Duplicate Student Name",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Student newStudent = new Student();
            newStudent.setName(name);
            newStudent.setCourse(programCode);
            newStudent.setYearLevel(year);
            newStudent.setProgramId(programId);

            boolean success = studentDAO.insertStudent(newStudent);
            if (!success) {
                showError("Failed to add student to database!");
                return;
            }

            loadStudentsIntoTable();
            showSuccess("✓ Student '" + name + "' added successfully!");

            JOptionPane.showMessageDialog(this,
                    "Student '" + name + "' has been successfully added!\n" +
                            "Student ID: S" + String.format("%03d", getLatestStudentId()),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            resetForm();

        } catch (Exception e) {
            showError("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleUpdateStudent() {
        if (selectedStudent == null) {
            showError("No student selected for update!");
            return;
        }

        String name = nameField.getText().trim();

        Program selectedProgram = (Program) programComboBox.getSelectedItem();
        if (selectedProgram == null || selectedProgram.getProgramId() == 0) {
            showError("Please select a program!");
            return;
        }
        int programId = selectedProgram.getProgramId();
        String programCode = selectedProgram.getProgramCode();

        Integer selectedYear = (Integer) yearComboBox.getSelectedItem();
        if (selectedYear == null) {
            showError("Please select a year level!");
            return;
        }
        int year = selectedYear;

        if (name.isEmpty()) {
            showError("All fields are required!");
            return;
        }

        // STRICT VALIDATION for update too
        if (!name.equals(selectedStudent.getName()) && isDuplicateStudentName(name)) {
            showError("Cannot update: Another student with the name \"" + name + "\" already exists!");
            JOptionPane.showMessageDialog(this,
                    "Cannot update student to name: \"" + name + "\"\n\n" +
                            "Another student with this name already exists in the system.\n" +
                            "Student names must be unique to avoid confusion.",
                    "Duplicate Student Name",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        selectedStudent.setName(name);
        selectedStudent.setCourse(programCode);
        selectedStudent.setYearLevel(year);
        selectedStudent.setProgramId(programId);

        boolean success = studentDAO.updateStudent(selectedStudent);
        if (success) {
            loadStudentsIntoTable();
            showSuccess("✓ Student '" + name + "' updated successfully!");

            JOptionPane.showMessageDialog(this,
                    "Student '" + name + "' has been successfully updated!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            resetForm();
        } else {
            showError("Failed to update student!");
        }
    }

    private boolean isDuplicateStudentName(String name) {
        for (Student student : students) {
            if (student.getName().equalsIgnoreCase(name.trim())) {
                // When updating, don't count the current student as a duplicate
                if (selectedStudent != null && student.getStudentId() == selectedStudent.getStudentId()) {
                    continue;
                }
                return true;
            }
        }
        return false;
    }

    private int getLatestStudentId() {
        int maxId = 0;
        for (Student student : students) {
            if (student.getStudentId() > maxId) {
                maxId = student.getStudentId();
            }
        }
        return maxId;
    }

    // FIXED SEARCH METHOD - Now properly searches by Student ID
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        String searchTermLower = searchTerm.toLowerCase();

        if (searchTerm.equals("Search students...") || searchTerm.isEmpty()) {
            loadStudentsIntoTable();
            return;
        }

        // FIRST: Load all students from database to ensure we have the data
        try {
            java.util.List<Student> allStudents = studentDAO.getAllStudents();
            students.clear();
            students.addAll(allStudents);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading students: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        int matchesFound = 0;

        for (Student student : students) {
            boolean matches = false;

            // 1. Search by name (case insensitive)
            if (student.getName().toLowerCase().contains(searchTermLower)) {
                matches = true;
            }
            // 2. Search by course/program (case insensitive)
            else if (student.getCourse().toLowerCase().contains(searchTermLower)) {
                matches = true;
            }
            // 3. Search by Student ID - FIXED!
            else {
                // Get the formatted ID (like "S001")
                String formattedId = "S" + String.format("%03d", student.getStudentId());
                String formattedIdLower = formattedId.toLowerCase();

                // Remove "S" from search term if present for numeric comparison
                String numericSearchTerm = searchTermLower;
                if (numericSearchTerm.startsWith("s")) {
                    numericSearchTerm = numericSearchTerm.substring(1);
                }

                // Try to match with formatted ID (e.g., "S001", "s001")
                if (formattedIdLower.contains(searchTermLower)) {
                    matches = true;
                }
                // Also check the 3-digit number part (e.g., "001")
                else if (String.format("%03d", student.getStudentId()).contains(numericSearchTerm)) {
                    matches = true;
                }
                // Also check raw ID number (e.g., "1")
                else if (String.valueOf(student.getStudentId()).contains(numericSearchTerm)) {
                    matches = true;
                }
                // Also check if search term matches exactly the formatted ID (e.g., "S056"
                // matches "S056")
                else if (formattedId.equalsIgnoreCase(searchTerm)) {
                    matches = true;
                }
            }

            if (matches) {
                matchesFound++;
                String yearText = getYearText(student.getYearLevel());
                tableModel.addRow(new Object[] {
                        "S" + String.format("%03d", student.getStudentId()),
                        student.getName(),
                        student.getCourse(),
                        yearText,
                        ""
                });
            }
        }

        if (matchesFound == 0) {
            JOptionPane.showMessageDialog(this,
                    "No students found matching: '" + searchField.getText() + "'\n" +
                            "Make sure the student ID exists in the database.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleListAll() {
        searchField.setText("Search students...");
        searchField.setForeground(TEXT_SECONDARY);
        loadStudentsIntoTable();
    }

    private void resetForm() {
        nameField.setText("");
        yearComboBox.setSelectedIndex(0);
        programComboBox.setSelectedIndex(0);
        errorLabel.setText("");
        errorLabel.setForeground(ERROR_COLOR);
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        cancelButton.setEnabled(false);
        selectedStudent = null;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setForeground(ERROR_COLOR);
    }

    private void showSuccess(String message) {
        errorLabel.setText(message);
        errorLabel.setForeground(SUCCESS_COLOR);
    }
}