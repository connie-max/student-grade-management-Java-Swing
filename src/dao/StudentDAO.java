package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Student;
import util.DBConnection;

public class StudentDAO {

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();

        String sql = "SELECT s.student_id, s.user_id, s.name, s.course, s.year_level, " +
                "s.program_id, p.program_code, p.program_name, u.username " +
                "FROM students s " +
                "LEFT JOIN users u ON s.user_id = u.user_id " +
                "LEFT JOIN programs p ON s.program_id = p.program_id " +
                "ORDER BY s.student_id";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getInt("year_level"),
                        rs.getString("username"));

                student.setProgramId(rs.getInt("program_id"));
                list.add(student);
            }

        } catch (SQLException e) {
            System.err.println("ERROR in getAllStudents: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

    // ULTIMATE WORKING deleteStudent method
    public boolean deleteStudent(int studentId) {
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            
            System.out.println("=== DELETE ATTEMPT ===");
            System.out.println("Student ID to delete: " + studentId);
            
            // METHOD 1: Try simple delete first
            System.out.println("Trying simple delete...");
            String sql = "DELETE FROM students WHERE student_id = ?";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    System.out.println("✅ SIMPLE DELETE SUCCESS: " + rowsAffected + " row(s) deleted");
                    return true;
                } else {
                    System.out.println("❌ No student found with ID: " + studentId);
                    return false;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ SIMPLE DELETE FAILED: " + e.getMessage());
            
            // If simple delete failed, try deleting grades first
            if (e.getMessage().contains("foreign") || e.getMessage().contains("constraint") || 
                e.getMessage().contains("Cannot delete")) {
                
                System.out.println("Foreign key constraint detected. Trying alternative method...");
                return deleteStudentWithGradesRemoval(studentId);
            }
            
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }
    
    // Alternative method that deletes grades first
    private boolean deleteStudentWithGradesRemoval(int studentId) {
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            System.out.println("=== ALTERNATIVE DELETE METHOD ===");
            
            // Step 1: Delete grades
            String deleteGradesSql = "DELETE FROM grades WHERE student_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteGradesSql)) {
                stmt.setInt(1, studentId);
                int gradesDeleted = stmt.executeUpdate();
                System.out.println("Deleted " + gradesDeleted + " grade record(s)");
            }
            
            // Step 2: Delete student
            String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteStudentSql)) {
                stmt.setInt(1, studentId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    conn.commit(); // Commit transaction
                    System.out.println("✅ ALTERNATIVE DELETE SUCCESS: Student deleted");
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ No student found with ID: " + studentId);
                    return false;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ ALTERNATIVE DELETE FAILED: " + e.getMessage());
            e.printStackTrace();
            
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error rolling back: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }

    // Get a single student by ID with program info
    public Student getStudentById(int studentId) {
        String sql = "SELECT s.student_id, s.user_id, s.name, s.course, s.year_level, " +
                "s.program_id, p.program_code, p.program_name, u.username " +
                "FROM students s " +
                "LEFT JOIN users u ON s.user_id = u.user_id " +
                "LEFT JOIN programs p ON s.program_id = p.program_id " +
                "WHERE s.student_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student(
                            rs.getInt("student_id"),
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("course"),
                            rs.getInt("year_level"),
                            rs.getString("username"));

                    student.setProgramId(rs.getInt("program_id"));
                    return student;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Insert student with program_id
    public boolean insertStudent(Student student) {
        String sql = "INSERT INTO students (user_id, name, course, year_level, program_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getCourse());
            stmt.setInt(4, student.getYearLevel());
            stmt.setInt(5, student.getProgramId());

            System.out.println("Inserting student with program_id: " + student.getProgramId());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update student with program_id
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, course = ?, year_level = ?, program_id = ? " +
                "WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, student.getName());
            stmt.setString(2, student.getCourse());
            stmt.setInt(3, student.getYearLevel());
            stmt.setInt(4, student.getProgramId());
            stmt.setInt(5, student.getStudentId());

            System.out.println("Updating student ID " + student.getStudentId() +
                    " with program_id: " + student.getProgramId());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search students with program info
    public List<Student> searchStudents(String keyword) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.user_id, s.name, s.course, s.year_level, " +
                "s.program_id, p.program_code, p.program_name, u.username " +
                "FROM students s " +
                "LEFT JOIN users u ON s.user_id = u.user_id " +
                "LEFT JOIN programs p ON s.program_id = p.program_id " +
                "WHERE s.name LIKE ? OR s.course LIKE ? OR p.program_code LIKE ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");
            stmt.setString(3, "%" + keyword + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Student student = new Student(
                            rs.getInt("student_id"),
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("course"),
                            rs.getInt("year_level"),
                            rs.getString("username"));

                    student.setProgramId(rs.getInt("program_id"));
                    list.add(student);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Get students by program
    public List<Student> getStudentsByProgram(int programId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.user_id, s.name, s.course, s.year_level, " +
                "s.program_id, u.username " +
                "FROM students s " +
                "LEFT JOIN users u ON s.user_id = u.user_id " +
                "WHERE s.program_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, programId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Student student = new Student(
                            rs.getInt("student_id"),
                            rs.getInt("user_id"),
                            rs.getString("name"),
                            rs.getString("course"),
                            rs.getInt("year_level"),
                            rs.getString("username"));

                    student.setProgramId(rs.getInt("program_id"));
                    list.add(student);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}