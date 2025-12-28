package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Grade;
import util.DBConnection;

public class GradeDAO {
    
    public List<Grade> getAllGrades() {
        List<Grade> grades = new ArrayList<>();
        // SIMPLIFIED: Just get basic grade data first
        String sql = "SELECT grade_id, student_id, subject_id, grade_value FROM grades ORDER BY grade_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Grade grade = new Grade();
                grade.setId(rs.getInt("grade_id"));
                grade.setStudentId(rs.getInt("student_id"));
                grade.setSubjectId(rs.getInt("subject_id"));
                grade.setGrade(rs.getDouble("grade_value"));
                grades.add(grade);
            }
            
            System.out.println("✓ getAllGrades loaded " + grades.size() + " grades from database");

        } catch (SQLException e) {
            System.err.println("❌ ERROR in getAllGrades: " + e.getMessage());
            System.err.println("SQL: " + sql);
            e.printStackTrace();
        }

        return grades;
    }

    public Grade getGradeById(int gradeId) {
        String sql = "SELECT * FROM grades WHERE grade_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Grade grade = new Grade();
                    grade.setId(rs.getInt("grade_id"));
                    grade.setStudentId(rs.getInt("student_id"));
                    grade.setSubjectId(rs.getInt("subject_id"));
                    grade.setGrade(rs.getDouble("grade_value"));
                    return grade;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR in getGradeById: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public Grade getGradeByStudentAndSubject(int studentId, int subjectId) {
        String sql = "SELECT * FROM grades WHERE student_id = ? AND subject_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, subjectId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Grade grade = new Grade();
                    grade.setId(rs.getInt("grade_id"));
                    grade.setStudentId(rs.getInt("student_id"));
                    grade.setSubjectId(rs.getInt("subject_id"));
                    grade.setGrade(rs.getDouble("grade_value"));
                    return grade;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR in getGradeByStudentAndSubject: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public boolean gradeExists(int studentId, int subjectId) {
        String sql = "SELECT COUNT(*) FROM grades WHERE student_id = ? AND subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, subjectId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean exists = rs.getInt(1) > 0;
                    System.out.println("✓ gradeExists check: studentId=" + studentId + 
                                     ", subjectId=" + subjectId + ", exists=" + exists);
                    return exists;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR in gradeExists: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public List<Grade> getGradesByStudent(int studentId) {
        List<Grade> grades = new ArrayList<>();
        // SIMPLIFIED: Just get the grades for this student
        String sql = "SELECT grade_id, student_id, subject_id, grade_value " +
                     "FROM grades WHERE student_id = ? ORDER BY subject_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Grade grade = new Grade();
                    grade.setId(rs.getInt("grade_id"));
                    grade.setStudentId(rs.getInt("student_id"));
                    grade.setSubjectId(rs.getInt("subject_id"));
                    grade.setGrade(rs.getDouble("grade_value"));
                    grades.add(grade);
                }
            }
            System.out.println("✓ getGradesByStudent loaded " + grades.size() + " grades for studentId=" + studentId);

        } catch (SQLException e) {
            System.err.println("❌ ERROR in getGradesByStudent: " + e.getMessage());
            e.printStackTrace();
        }

        return grades;
    }

    public int getTotalGrades() {
        String sql = "SELECT COUNT(*) FROM grades";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("✓ Total grades in database: " + count);
                return count;
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR in getTotalGrades: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    public double getAverageGrade() {
        String sql = "SELECT AVG(grade_value) FROM grades";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                double avg = rs.getDouble(1);
                System.out.println("✓ Average grade: " + avg);
                return avg;
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR in getAverageGrade: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    // Insert a new grade - FIXED AND SIMPLIFIED
    public boolean addGrade(Grade grade) {
        String sql = "INSERT INTO grades (student_id, subject_id, grade_value) VALUES (?, ?, ?)";
        System.out.println("🔄 Attempting to add grade: studentId=" + grade.getStudentId() + 
                         ", subjectId=" + grade.getSubjectId() + ", grade=" + grade.getGrade());
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, grade.getStudentId());
            stmt.setInt(2, grade.getSubjectId());
            stmt.setDouble(3, grade.getGrade());

            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated grade ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int newId = generatedKeys.getInt(1);
                        grade.setId(newId);
                        System.out.println("✅ Grade added successfully! New grade_id: " + newId);
                    }
                }
                return true;
            } else {
                System.err.println("❌ Failed to add grade - no rows affected");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR in addGrade: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
        }
        return false;
    }

    // Update existing grade
    public boolean updateGrade(Grade grade) {
        String sql = "UPDATE grades SET grade_value = ? WHERE grade_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, grade.getGrade());
            stmt.setInt(2, grade.getId());

            int rowsAffected = stmt.executeUpdate();
            System.out.println("✓ updateGrade affected " + rowsAffected + " rows");
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("❌ ERROR in updateGrade: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Delete grade by ID
    public boolean deleteGrade(int gradeId) {
        String sql = "DELETE FROM grades WHERE grade_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, gradeId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("✓ deleteGrade affected " + rowsAffected + " rows");
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("❌ ERROR in deleteGrade: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get grades by subject
    public List<Grade> getGradesBySubject(int subjectId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT grade_id, student_id, subject_id, grade_value " +
                     "FROM grades WHERE subject_id = ? ORDER BY grade_value DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Grade grade = new Grade();
                    grade.setId(rs.getInt("grade_id"));
                    grade.setStudentId(rs.getInt("student_id"));
                    grade.setSubjectId(rs.getInt("subject_id"));
                    grade.setGrade(rs.getDouble("grade_value"));
                    grades.add(grade);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR in getGradesBySubject: " + e.getMessage());
            e.printStackTrace();
        }

        return grades;
    }
    
    // NEW: Test if database connection is working
    public boolean testConnection() {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database connection is working!");
                conn.close();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
        }
        return false;
    }
    
    // NEW: Get student name for a grade (helper method)
    public String getStudentName(int studentId) {
        String sql = "SELECT name FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR in getStudentName: " + e.getMessage());
        }
        return "Unknown Student";
    }
    
    // NEW: Get subject name for a grade (helper method)
    public String getSubjectName(int subjectId) {
        String sql = "SELECT subject_name FROM subjects WHERE subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, subjectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("subject_name");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR in getSubjectName: " + e.getMessage());
        }
        return "Unknown Subject";
    }
}