package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Subject;
import util.DBConnection;

public class SubjectDAO {

    // Get all subjects with program filtering support
    public List<Subject> getAllSubjects() {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY program_code, year_level, subject_name";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                subjects.add(extractSubjectFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return subjects;
    }

    // Get subjects filtered by program and year level
    public List<Subject> getSubjectsByProgramAndYear(String programCode, int yearLevel) {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE program_code=? AND year_level=? ORDER BY subject_name";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, programCode);
            stmt.setInt(2, yearLevel);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(extractSubjectFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return subjects;
    }

    // Get subjects by program only
    public List<Subject> getSubjectsByProgram(String programCode) {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE program_code=? ORDER BY year_level, subject_name";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, programCode);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(extractSubjectFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return subjects;
    }

    // Get subjects by year level only
    public List<Subject> getSubjectsByYearLevel(int yearLevel) {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE year_level=? ORDER BY program_code, subject_name";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, yearLevel);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subjects.add(extractSubjectFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return subjects;
    }

    // Get subject by ID
    public Subject getSubjectById(int subjectId) {
        String sql = "SELECT * FROM subjects WHERE subject_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractSubjectFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Check if subject already exists (for validation)
    public boolean subjectExists(String name, String programCode, int yearLevel) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE LOWER(subject_name)=LOWER(?) " +
                "AND program_code=? AND year_level=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, programCode);
            stmt.setInt(3, yearLevel);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Check if subject exists (excluding current subject for updates)
    public boolean subjectExistsExcludingCurrent(int currentSubjectId, String name, String programCode, int yearLevel) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE LOWER(subject_name)=LOWER(?) " +
                "AND program_code=? AND year_level=? AND subject_id != ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, programCode);
            stmt.setInt(3, yearLevel);
            stmt.setInt(4, currentSubjectId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // NEW: Check if teacher is already assigned to a subject in the same year level
    // and program
    public boolean isTeacherAssigned(int teacherId, int yearLevel, String programCode, int excludeSubjectId) {
        String sql = "SELECT COUNT(*) FROM subjects WHERE teacher_id = ? AND year_level = ? AND program_code = ? AND subject_id != ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, teacherId);
            stmt.setInt(2, yearLevel);
            stmt.setString(3, programCode);
            stmt.setInt(4, excludeSubjectId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Insert new subject with all fields - UPDATED WITH TEACHER ID
    public boolean addSubject(Subject subject) {
        String sql = "INSERT INTO subjects (subject_name, description, program_code, year_level, units, teacher_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, subject.getName());
            stmt.setString(2, subject.getDescription());
            stmt.setString(3, subject.getProgramCode());
            stmt.setInt(4, subject.getYearLevel());
            stmt.setInt(5, subject.getUnits());
            stmt.setInt(6, subject.getTeacherId()); // NEW: teacher_id

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                // Get generated subject_id
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        subject.setSubjectId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Update existing subject with all fields - UPDATED WITH TEACHER ID
    public boolean updateSubject(Subject subject) {
        String sql = "UPDATE subjects SET subject_name=?, description=?, program_code=?, " +
                "year_level=?, units=?, teacher_id=? WHERE subject_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, subject.getName());
            stmt.setString(2, subject.getDescription());
            stmt.setString(3, subject.getProgramCode());
            stmt.setInt(4, subject.getYearLevel());
            stmt.setInt(5, subject.getUnits());
            stmt.setInt(6, subject.getTeacherId()); // NEW: teacher_id
            stmt.setInt(7, subject.getSubjectId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete subject
    public boolean deleteSubject(int subjectId) {
        Connection conn = null;
        PreparedStatement deleteGradesStmt = null;
        PreparedStatement deleteSubjectStmt = null;

        try {
            // Get connection
            conn = DBConnection.getConnection();
            if (conn == null) {
                System.err.println("ERROR: Could not get database connection");
                return false;
            }

            // Start transaction
            conn.setAutoCommit(false);

            System.out.println("DEBUG: Starting deletion of subject ID: " + subjectId);

            // STEP 1: Delete all grades associated with this subject
            String deleteGradesSql = "DELETE FROM grades WHERE subject_id = ?";
            deleteGradesStmt = conn.prepareStatement(deleteGradesSql);
            deleteGradesStmt.setInt(1, subjectId);
            int gradesDeleted = deleteGradesStmt.executeUpdate();
            System.out.println("DEBUG: Deleted " + gradesDeleted + " grade records for subject " + subjectId);

            // STEP 2: Delete the subject itself
            String deleteSubjectSql = "DELETE FROM subjects WHERE subject_id = ?";
            deleteSubjectStmt = conn.prepareStatement(deleteSubjectSql);
            deleteSubjectStmt.setInt(1, subjectId);
            int subjectDeleted = deleteSubjectStmt.executeUpdate();
            System.out.println("DEBUG: Subject deletion result: " + subjectDeleted + " row(s) affected");

            // Commit the transaction
            conn.commit();
            System.out.println("DEBUG: Transaction committed successfully");

            return subjectDeleted > 0;

        } catch (SQLException e) {
            System.err.println("ERROR deleting subject " + subjectId + ":");
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());

            // Rollback transaction on error
            try {
                if (conn != null) {
                    conn.rollback();
                    System.out.println("DEBUG: Transaction rolled back due to error");
                }
            } catch (SQLException rollbackEx) {
                System.err.println("ERROR during rollback: " + rollbackEx.getMessage());
            }

            e.printStackTrace();
            return false;

        } finally {
            // Clean up resources
            try {
                if (deleteGradesStmt != null)
                    deleteGradesStmt.close();
                if (deleteSubjectStmt != null)
                    deleteSubjectStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset auto-commit
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("ERROR closing resources: " + e.getMessage());
            }
        }
    }

    // Helper method to extract Subject from ResultSet - UPDATED WITH TEACHER ID
    private Subject extractSubjectFromResultSet(ResultSet rs) throws SQLException {
        Subject subject = new Subject();
        subject.setSubjectId(rs.getInt("subject_id"));
        subject.setName(rs.getString("subject_name")); // ✅ CHANGED HERE: "subject_name" → name
        subject.setDescription(rs.getString("description"));
        subject.setProgramCode(rs.getString("program_code"));
        subject.setYearLevel(rs.getInt("year_level"));
        subject.setUnits(rs.getInt("units"));
        subject.setTeacherId(rs.getInt("teacher_id"));
        return subject; // ✅ No status field needed
    }

    // Get count of subjects (for statistics)
    public int getSubjectCount() {
        String sql = "SELECT COUNT(*) FROM subjects";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Get total units (for statistics)
    public int getTotalUnits() {
        String sql = "SELECT SUM(units) FROM subjects";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}