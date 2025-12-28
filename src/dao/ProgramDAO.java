package dao;

import model.Program;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProgramDAO {
    
    // Get all programs
    public List<Program> getAllPrograms() {
        List<Program> programs = new ArrayList<>();
        String sql = "SELECT * FROM programs ORDER BY program_code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Program program = new Program(
                    rs.getInt("program_id"),
                    rs.getString("program_code"),
                    rs.getString("program_name"),
                    rs.getInt("duration_years")
                );
                programs.add(program);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return programs;
    }
    
    // Get program by ID
    public Program getProgramById(int programId) {
        String sql = "SELECT * FROM programs WHERE program_id = ?";
        Program program = null;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, programId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                program = new Program(
                    rs.getInt("program_id"),
                    rs.getString("program_code"),
                    rs.getString("program_name"),
                    rs.getInt("duration_years")
                );
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return program;
    }
    
    // Get program by code
    public Program getProgramByCode(String programCode) {
        String sql = "SELECT * FROM programs WHERE program_code = ?";
        Program program = null;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, programCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                program = new Program(
                    rs.getInt("program_id"),
                    rs.getString("program_code"),
                    rs.getString("program_name"),
                    rs.getInt("duration_years")
                );
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return program;
    }
}