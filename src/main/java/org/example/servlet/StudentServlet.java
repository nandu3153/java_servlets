
package org.example.servlet;

import org.example.dao.StudentDAO;
import org.example.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    private StudentDAO studentDAO;

    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
        System.out.println("StudentServlet initialized!");
    }


    // READ: Display all students
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        try {
            List<Student> students = studentDAO.getAllStudents();

            PrintWriter out = response.getWriter();

            String contextPath = request.getContextPath();

            out.println("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Student Management System</title>

                        <style>
                            * {
                                box-sizing: border-box;
                            }

                            body {
                                font-family: Arial, sans-serif;
                                background: #f4f6fb;
                                margin: 0;
                                padding: 30px;
                                color: #222;
                            }

                            .container {
                                max-width: 1200px;
                                margin: auto;
                            }

                            h1 {
                                color: #172554;
                            }

                            .card {
                                background: white;
                                padding: 24px;
                                border-radius: 12px;
                                margin-bottom: 25px;
                                box-shadow: 0 2px 10px rgba(0,0,0,0.06);
                            }

                            .form-grid {
                                display: grid;
                                grid-template-columns: repeat(3, 1fr);
                                gap: 15px;
                            }

                            label {
                                display: block;
                                font-weight: bold;
                                margin-bottom: 7px;
                            }

                            input {
                                width: 100%;
                                padding: 11px;
                                border: 1px solid #ccc;
                                border-radius: 6px;
                                font-size: 15px;
                            }

                            button {
                                border: none;
                                padding: 10px 15px;
                                border-radius: 6px;
                                cursor: pointer;
                                color: white;
                                font-weight: bold;
                            }

                            .add-btn {
                                background: #16a34a;
                                margin-top: 18px;
                            }

                            .update-btn {
                                background: #2563eb;
                            }

                            .delete-btn {
                                background: #dc2626;
                            }

                            .table-wrapper {
                                overflow-x: auto;
                            }

                            table {
                                width: 100%;
                                border-collapse: collapse;
                                background: white;
                            }

                            th, td {
                                padding: 13px;
                                border: 1px solid #ddd;
                                text-align: left;
                            }

                            th {
                                background: #2563eb;
                                color: white;
                            }

                            tr:nth-child(even) {
                                background: #f1f5f9;
                            }

                            .actions {
                                min-width: 320px;
                            }

                            .actions form {
                                display: inline-flex;
                                gap: 7px;
                                align-items: center;
                                margin: 3px;
                            }

                            .actions input {
                                width: 95px;
                            }

                            .actions input.name-input {
                                width: 120px;
                            }

                            .message {
                                padding: 13px;
                                margin-bottom: 20px;
                                border-radius: 6px;
                                background: #dcfce7;
                                color: #166534;
                            }

                            .error {
                                background: #fee2e2;
                                color: #991b1b;
                            }

                            @media(max-width: 700px) {
                                body {
                                    padding: 15px;
                                }

                                .form-grid {
                                    grid-template-columns: 1fr;
                                }
                            }
                        </style>
                    </head>

                    <body>
                    <div class="container">

                        <h1>Student Management System</h1>
                        <p>Manage your student records using PostgreSQL.</p>
                    """);

            // Display operation messages
            String message = request.getParameter("message");

            if (message != null) {
                String messageText = switch (message) {
                    case "added" -> "Student added successfully!";
                    case "updated" -> "Student updated successfully!";
                    case "deleted" -> "Student deleted successfully!";
                    case "notfound" -> "No student found with that ID.";
                    case "invalid" -> "Please enter valid student details.";
                    case "exists" -> "A student with that ID already exists.";
                    case "error" -> "Something went wrong. Check the server logs.";
                    default -> "";
                };

                if (!messageText.isEmpty()) {
                    String cssClass = message.equals("error")
                            || message.equals("invalid")
                            || message.equals("exists")
                            || message.equals("notfound")
                            ? "message error" : "message";

                    out.println("<div class='" + cssClass + "'>"
                            + messageText + "</div>");
                }
            }

            // ADD STUDENT FORM
            out.println("""
                    <div class="card">
                        <h2>Add New Student</h2>

                        <form method="post" action="%s">

                            <input type="hidden" name="action" value="add">

                            <div class="form-grid">

                                <div>
                                    <label>Student ID</label>
                                    <input type="number" name="id"
                                           placeholder="Enter ID" required>
                                </div>

                                <div>
                                    <label>Student Name</label>
                                    <input type="text" name="name"
                                           placeholder="Enter name" required>
                                </div>

                                <div>
                                    <label>Marks</label>
                                    <input type="number" name="marks"
                                           placeholder="Enter marks"
                                           min="0" max="100" step="0.01"
                                           required>
                                </div>

                            </div>

                            <button class="add-btn" type="submit">
                                + Add Student
                            </button>

                        </form>
                    </div>

                    <div class="card">
                        <h2>All Students</h2>
                        <div class="table-wrapper">
                        <table>
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Name</th>
                                    <th>Marks</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                    """.formatted(contextPath + "/students"));

            // DISPLAY STUDENTS WITH UPDATE AND DELETE FORMS
            for (Student student : students) {

                out.println("<tr>");

                out.println("<td>" + student.getId() + "</td>");

                out.println("<td>"
                        + escapeHtml(student.getName()) + "</td>");

                out.println("<td>" + student.getMarks() + "</td>");

                out.println("<td class='actions'>");

                // UPDATE FORM
                out.println("""
                        <form method="post" action="%s">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="%d">

                            <input class="name-input" type="text"
                                   name="name" value="%s" required>

                            <input type="number" name="marks"
                                   value="%s" min="0" max="100"
                                   step="0.01" required>

                            <button class="update-btn" type="submit">
                                Update
                            </button>
                        </form>
                        """.formatted(
                        contextPath + "/students",
                        student.getId(),
                        escapeHtml(student.getName()),
                        student.getMarks()
                ));

                // DELETE FORM
                out.println("""
                        <form method="post" action="%s"
                              onsubmit="return confirm('Are you sure you want to delete this student?');">

                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="%d">

                            <button class="delete-btn" type="submit">
                                Delete
                            </button>

                        </form>
                        """.formatted(
                        contextPath + "/students",
                        student.getId()
                ));

                out.println("</td>");
                out.println("</tr>");
            }

            out.println("""
                            </tbody>
                        </table>
                        </div>
                        <h3>Total Students: %d</h3>
                    </div>

                    </div>
                    </body>
                    </html>
                    """.formatted(students.size()));

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to retrieve students", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to retrieve student records."
            );
        }
    }


    // CREATE, UPDATE, DELETE: Process submitted forms
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        String redirectPath = request.getContextPath() + "/students";

        try {

            if ("add".equals(action)) {

                int id = Integer.parseInt(request.getParameter("id"));
                String name = request.getParameter("name").trim();
                double marks = Double.parseDouble(
                        request.getParameter("marks")
                );

                if (!isValid(name, marks)) {
                    response.sendRedirect(redirectPath + "?message=invalid");
                    return;
                }

                Student student = new Student(id, name, marks);

                studentDAO.addStudent(student);

                response.sendRedirect(redirectPath + "?message=added");

            } else if ("update".equals(action)) {

                int id = Integer.parseInt(request.getParameter("id"));
                String name = request.getParameter("name").trim();
                double marks = Double.parseDouble(
                        request.getParameter("marks")
                );

                if (!isValid(name, marks)) {
                    response.sendRedirect(redirectPath + "?message=invalid");
                    return;
                }

                Student student = new Student(id, name, marks);

                boolean updated = studentDAO.updateStudent(student);

                if (updated) {
                    response.sendRedirect(redirectPath + "?message=updated");
                } else {
                    response.sendRedirect(redirectPath + "?message=notfound");
                }

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(request.getParameter("id"));

                boolean deleted = studentDAO.deleteStudent(id);

                if (deleted) {
                    response.sendRedirect(redirectPath + "?message=deleted");
                } else {
                    response.sendRedirect(redirectPath + "?message=notfound");
                }

            } else {

                response.sendRedirect(redirectPath + "?message=invalid");
            }

        } catch (NumberFormatException e) {

            response.sendRedirect(redirectPath + "?message=invalid");

        } catch (SQLException e) {

            getServletContext().log(
                    "Database operation failed: " + action, e
            );

            if ("add".equals(action) && "23505".equals(e.getSQLState())) {
                response.sendRedirect(redirectPath + "?message=exists");
            } else {
                response.sendRedirect(redirectPath + "?message=error");
            }
        }
    }


    // Validate user input
    private boolean isValid(String name, double marks) {

        return name != null
                && !name.isBlank()
                && marks >= 0
                && marks <= 100
                && Double.isFinite(marks);
    }


    // Prevent HTML injection when displaying student names
    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
