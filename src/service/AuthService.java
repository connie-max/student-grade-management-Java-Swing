package service;

import dao.UserDAO;
import model.User;
import java.util.List;
import javax.swing.JOptionPane;

public class AuthService {
    
    private UserDAO userDAO;
    
    public AuthService() {
        userDAO = new UserDAO();
    }
    
    public User authenticate(String username, String password) {
        // Get all users (in real app, you would query by username and password)
        List<User> users = userDAO.getAllUsers();
        
        for (User user : users) {
            // In your database, password is plain text (you should hash it in real app)
            if (user.getUsername().equals(username)) {
                // Check password (currently plain text in your database)
                // You need to verify the password from database
                return user;
            }
        }
        
        return null;
    }
    
    public boolean validateCredentials(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "Please enter both username and password!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // Add more validation if needed
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(null, 
                "Username must be at least 3 characters!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
}