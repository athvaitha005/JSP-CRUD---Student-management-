
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.model.student" %>

<%
    List<student> students =
        (List<student>) request.getAttribute("students");

    student editingStudent =
        (student) request.getAttribute("editingStudent");

    String message = (String) session.getAttribute("message");
    session.removeAttribute("message");
%>

<!DOCTYPE html>
<html>
<head>

    <title>Student Management System</title>
</head>

<body>

<h1>Student Management System</h1>

<% if (message != null) { %>
    <p style="color:red;"><%= message %></p>
<% } %>

<h2>
    <%= editingStudent == null ? "Add Student" : "Edit Student" %>
</h2>

<form action="students" method="post">

    <input type="hidden" name="action"
           value="<%= editingStudent == null ? "add" : "update" %>">

    <% if (editingStudent != null) { %>
        <input type="hidden" name="id"
               value="<%= editingStudent.getId() %>">
    <% } %>

    Name:
    <input type="text" name="name"
           value="<%= editingStudent == null ? "" : editingStudent.getName() %>"
           required>
    <br><br>

    Email:
    <input type="email" name="email"
           value="<%= editingStudent == null ? "" : editingStudent.getEmail() %>"
           required>
    <br><br>

    Course:
    <input type="text" name="course"
           value="<%= editingStudent == null ? "" : editingStudent.getCourse() %>"
           required>
    <br><br>

    Age:
    <input type="number" name="age"
           min="0" step="1"
           value="<%= editingStudent == null ? "" : editingStudent.getAge() %>"
           required>
    <br><br>

    <button type="submit">
        <%= editingStudent == null ? "Add Student" : "Update Student" %>
    </button>

    <% if (editingStudent != null) { %>
        <a href="students">Cancel</a>
    <% } %>

</form>

<hr>

<h2>Student List</h2>

<table border="1" cellpadding="10">

    <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Email</th>
        <th>Course</th>
        <th>Age</th>
        <th>Actions</th>
    </tr>

    <% if (students != null && !students.isEmpty()) {
        for (student s : students) { %>

        <tr>
            <td><%= s.getId() %></td>
            <td><%= s.getName() %></td>
            <td><%= s.getEmail() %></td>
            <td><%= s.getCourse() %></td>
            <td><%= s.getAge() %></td>

            <td>
                <a href="students?action=edit&id=<%= s.getId() %>">
                    Edit
                </a>

                <form action="students" method="post"
                      style="display:inline;">

                    <input type="hidden" name="action" value="delete">

                    <input type="hidden" name="id"
                           value="<%= s.getId() %>">

                    <button type="submit">Delete</button>

                </form>
            </td>
        </tr>

    <% }
    } else { %>

        <tr>
            <td colspan="6">No students found.</td>
        </tr>

    <% } %>

</table>

</body>
</html>
