
package org.example.servlet;

import org.example.dao.StudentDAO;
import org.example.model.student;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.ServletException;

import java.io.IOException;
import java.util.List;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    private StudentDAO studentDAO;

    @Override
    public void init() {
        studentDAO = new StudentDAO();
    }

    // READ and EDIT
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("edit".equals(action)) {

            int id = Integer.parseInt(request.getParameter("id"));

            student s = studentDAO.getStudentById(id);

            request.setAttribute("editingStudent", s);
        }

        List<student> students = studentDAO.getAllStudents();

        request.setAttribute("students", students);

        request.getRequestDispatcher("/student-list.jsp")
                .forward(request, response);
    }

    // CREATE, UPDATE and DELETE
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equals(action) || "update".equals(action)) {

            int age;

            try {
                age = Integer.parseInt(request.getParameter("age"));

                if (age < 0) {
                    response.sendError(400, "Age cannot be negative.");
                    return;
                }

            } catch (NumberFormatException e) {
                response.sendError(400, "Please enter a valid age.");
                return;
            }

            student s = new student();
            s.setName(request.getParameter("name"));
            s.setEmail(request.getParameter("email"));
            s.setCourse(request.getParameter("course"));
            s.setAge(age);

            if ("add".equals(action)) {

                boolean added = studentDAO.addStudent(s);

                if (!added) {
                    request.getSession().setAttribute(
                            "message",
                            "Email already exists! Please use another email."
                    );
                }

            } else {

                s.setId(Integer.parseInt(request.getParameter("id")));

                studentDAO.updateStudent(s);
            }

        } else if ("delete".equals(action)) {

            int id = Integer.parseInt(request.getParameter("id"));

            studentDAO.deleteStudent(id);
        }

        response.sendRedirect(request.getContextPath() + "/students");
    }
}
