package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

class SideBarPanel extends JPanel {

    private JButton studentsBtn;
    private JButton subjectsBtn;
    private JButton gradesBtn;
    private JButton teachersBtn;

    private PanelSwitcher panelSwitcher;

    // Interface for panel switching
    public interface PanelSwitcher {
        void showStudentPanel();

        void showSubjectPanel();

        void showGradePanel();

        void showTeachersPanel();
    }

    public SideBarPanel(PanelSwitcher switcher) {
        this.panelSwitcher = switcher;

        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(250, 0));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(226, 232, 240)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 20, 5, 20);
        gbc.weightx = 1.0;

        // Header section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new GridBagLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(30, 0, 40, 0));

        JLabel title = new JLabel("Student & Grade");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Management");
        subtitle.setFont(new Font("Arial", Font.BOLD, 18));
        subtitle.setForeground(new Color(30, 41, 59));

        GridBagConstraints headerGbc = new GridBagConstraints();
        headerGbc.gridwidth = GridBagConstraints.REMAINDER;
        headerGbc.fill = GridBagConstraints.HORIZONTAL;
        headerGbc.insets = new Insets(2, 0, 2, 0);

        headerPanel.add(title, headerGbc);
        headerPanel.add(subtitle, headerGbc);
        headerGbc.insets = new Insets(20, 0, 0, 0);

        gbc.gridy = 0;
        add(headerPanel, gbc);

        // Initialize buttons with rounded design
        studentsBtn = createModernButton("Students", true); // Active by default
        subjectsBtn = createModernButton("Subjects", false);
        gradesBtn = createModernButton("Grades", false);
        teachersBtn = createModernButton("Teachers", false);

        // Add action listeners
        studentsBtn.addActionListener((ActionEvent e) -> {
            updateButtonStates(studentsBtn);
            panelSwitcher.showStudentPanel();
        });

        subjectsBtn.addActionListener((ActionEvent e) -> {
            updateButtonStates(subjectsBtn);
            panelSwitcher.showSubjectPanel();
        });

        gradesBtn.addActionListener((ActionEvent e) -> {
            updateButtonStates(gradesBtn);
            panelSwitcher.showGradePanel();
        });

        teachersBtn.addActionListener((ActionEvent e) -> {
            updateButtonStates(teachersBtn);
            panelSwitcher.showTeachersPanel();
        });

        // Add buttons with spacing
        gbc.gridy = 1;
        gbc.insets = new Insets(10, 20, 5, 20);
        add(studentsBtn, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 20, 5, 20);
        add(subjectsBtn, gbc);

        gbc.gridy = 3;
        add(gradesBtn, gbc);

        gbc.gridy = 4;
        add(teachersBtn, gbc);

        // Add filler to push content to top
        gbc.gridy = 5;
        gbc.weighty = 1.0;
        add(new JPanel(), gbc);
    }

    private JButton createModernButton(String text, boolean active) {
        JButton button = new JButton(text);

        // Set button properties
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setPreferredSize(new Dimension(200, 45));
        button.setHorizontalAlignment(JButton.LEFT);

        // Set border for rounded effect
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? new Color(59, 130, 246) : new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)));

        // Set colors based on active state
        if (active) {
            button.setBackground(new Color(59, 130, 246));
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(59, 130, 246), 1),
                    BorderFactory.createEmptyBorder(0, 20, 0, 20)));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(new Color(100, 116, 139));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                    BorderFactory.createEmptyBorder(0, 20, 0, 20)));
        }

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(new Color(59, 130, 246))) {
                    button.setBackground(new Color(241, 245, 249));
                    button.setForeground(new Color(59, 130, 246));
                    button.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                            BorderFactory.createEmptyBorder(0, 20, 0, 20)));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(new Color(59, 130, 246))) {
                    button.setBackground(Color.WHITE);
                    button.setForeground(new Color(100, 116, 139));
                    button.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                            BorderFactory.createEmptyBorder(0, 20, 0, 20)));
                }
            }
        });

        return button;
    }

    private void updateButtonStates(JButton activeButton) {
        // Reset all buttons
        JButton[] buttons = { studentsBtn, subjectsBtn, gradesBtn, teachersBtn};

        for (JButton button : buttons) {
            if (button == activeButton) {
                // Set as active
                button.setBackground(new Color(59, 130, 246));
                button.setForeground(Color.WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(59, 130, 246), 1),
                        BorderFactory.createEmptyBorder(0, 20, 0, 20)));
            } else {
                // Set as inactive
                button.setBackground(Color.WHITE);
                button.setForeground(new Color(100, 116, 139));
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                        BorderFactory.createEmptyBorder(0, 20, 0, 20)));
            }
        }
    }
}