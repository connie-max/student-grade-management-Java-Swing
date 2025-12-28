package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Lesson;
import util.DBConnection;

public class LessonDAO {

    // Add subject
    public boolean addLesson(Lesson lesson) {
        String sql = "INSERT INTO subjects (subject_name, units) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lesson.getSubjectName());
            ps.setInt(2, lesson.getUnits());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all subjects
    public List<Lesson> getAllLessons() {
        List<Lesson> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Lesson lesson = new Lesson(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name"),
                        rs.getInt("units")
                );
                list.add(lesson);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Update subject
    public boolean updateLesson(Lesson lesson) {
        String sql = "UPDATE subjects SET subject_name=?, units=? WHERE subject_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lesson.getSubjectName());
            ps.setInt(2, lesson.getUnits());
            ps.setInt(3, lesson.getSubjectId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete subject
    public boolean deleteLesson(int id) {
        String sql = "DELETE FROM subjects WHERE subject_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
