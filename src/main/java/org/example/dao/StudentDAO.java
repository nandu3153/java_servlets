
package org.example.dao;

import org.example.model.Student;
import org.example.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // READ: Retrieve all students
    public List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT id, name, marks FROM student ORDER BY id";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("marks")
                );

                students.add(student);
            }
        }

        return students;
    }


    // CREATE: Add a new student
    public boolean addStudent(Student student) throws SQLException {

        String sql =
                "INSERT INTO student (id, name, marks) VALUES (?, ?, ?)";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, student.getId());
            ps.setString(2, student.getName());
            ps.setDouble(3, student.getMarks());

            return ps.executeUpdate() == 1;
        }
    }


    // UPDATE: Modify an existing student
    public boolean updateStudent(Student student) throws SQLException {

        String sql =
                "UPDATE student SET name = ?, marks = ? WHERE id = ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, student.getName());
            ps.setDouble(2, student.getMarks());
            ps.setInt(3, student.getId());

            return ps.executeUpdate() == 1;
        }
    }


    // DELETE: Remove a student
    public boolean deleteStudent(int id) throws SQLException {

        String sql = "DELETE FROM student WHERE id = ?";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }
}
