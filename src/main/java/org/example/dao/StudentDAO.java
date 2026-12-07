
package org.example.dao;

import org.example.model.student;
import org.example.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // CREATE: Add student
    public boolean addStudent(student s) {

        String checkSql = "SELECT id FROM students WHERE email = ?";
        String insertSql = "INSERT INTO students (name, email, course, age) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Check duplicate email
            try (PreparedStatement check = con.prepareStatement(checkSql)) {
                check.setString(1, s.getEmail());

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Insert student
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setString(1, s.getName());
                ps.setString(2, s.getEmail());
                ps.setString(3, s.getCourse());
                ps.setInt(4, s.getAge());

                ps.executeUpdate();
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // READ: Get all students
    public List<student> getAllStudents() {

        List<student> students = new ArrayList<>();

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                student s = new student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("course"),
                        rs.getInt("age")
                );

                students.add(s);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return students;
    }

    // READ: Get one student by ID
    public student getStudentById(int id) {

        student s = null;

        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = new student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("course"),
                            rs.getInt("age")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return s;
    }

    // UPDATE: Update student
    public void updateStudent(student s) {

        String sql = "UPDATE students SET name=?, email=?, course=?, age=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getCourse());
            ps.setInt(4, s.getAge());
            ps.setInt(5, s.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE: Delete student and reset ID when table becomes empty
    public void deleteStudent(int id) {

        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            // Check whether any students remain
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT COUNT(*) FROM students")) {

                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate(
                            "ALTER TABLE students AUTO_INCREMENT = 1"
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
