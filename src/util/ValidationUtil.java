package util;

import java.util.regex.Pattern;
import javax.swing.JTextField;
import javax.swing.JComboBox;

public class ValidationUtil {
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    // Phone validation pattern (simple)
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9\\-\\+\\s\\(\\)]{7,15}$");
    
    // Grade validation (1.0 - 5.0)
    private static final Pattern GRADE_PATTERN = 
        Pattern.compile("^[1-5](\\.\\d{1,2})?$");
    
    // Check if field is empty
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
    
    // Check if JTextField is empty
    public static boolean isFieldEmpty(JTextField field) {
        return field.getText().trim().isEmpty();
    }
    
    // Validate email format
    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && EMAIL_PATTERN.matcher(email).matches();
    }
    
    // Validate phone format
    public static boolean isValidPhone(String phone) {
        return !isEmpty(phone) && PHONE_PATTERN.matcher(phone).matches();
    }
    
    // Validate grade format (1.0 - 5.0)
    public static boolean isValidGrade(String gradeStr) {
        if (isEmpty(gradeStr)) return false;
        
        try {
            double grade = Double.parseDouble(gradeStr);
            return grade >= 1.0 && grade <= 5.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // Validate year level (1-5)
    public static boolean isValidYearLevel(String yearStr) {
        if (isEmpty(yearStr)) return false;
        
        try {
            int year = Integer.parseInt(yearStr);
            return year >= 1 && year <= 5;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // Validate units (1-10)
    public static boolean isValidUnits(String unitsStr) {
        if (isEmpty(unitsStr)) return false;
        
        try {
            int units = Integer.parseInt(unitsStr);
            return units >= 1 && units <= 10;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // Check if selection is made in combobox
    public static boolean isSelected(JComboBox<?> comboBox) {
        return comboBox.getSelectedItem() != null;
    }
    
    // Get numeric value from string with validation
    public static Double parseGrade(String gradeStr) {
        try {
            return Double.parseDouble(gradeStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Get integer value from string with validation
    public static Integer parseInt(String intStr) {
        try {
            return Integer.parseInt(intStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Trim and validate text
    public static String cleanText(String text) {
        if (text == null) return "";
        return text.trim();
    }
    
    // Check if string contains only letters and spaces
    public static boolean isAlphaSpace(String text) {
        return text.matches("[a-zA-Z\\s]+");
    }
}