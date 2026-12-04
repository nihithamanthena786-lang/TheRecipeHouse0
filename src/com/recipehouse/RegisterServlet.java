package com.recipehouse;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Sign-up page.  GET /register = show the form,  POST /register = create the account.
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(response, "", "", "");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        if (name == null) name = "";
        if (email == null) email = "";
        if (password == null) password = "";
        if (confirm == null) confirm = "";
        name = name.trim();
        email = email.trim().toLowerCase();

        // check every field, show the first problem found
        String error = "";
        if (name.equals("")) {
            error = "Please enter your name.";
        } else if (!email.contains("@") || !email.contains(".")) {
            error = "Please enter a valid email.";
        } else if (password.length() < 6) {
            error = "Password must have at least 6 characters.";
        } else if (!password.equals(confirm)) {
            error = "Passwords do not match.";
        }

        if (!error.equals("")) {
            showForm(response, error, name, email);
            return;
        }

        User user = new User(name, email, UserData.hash(password));
        if (!UserData.addUser(user)) {
            showForm(response, "This email is already registered.", name, email);
            return;
        }
        response.sendRedirect("login?registered=1");
    }

    // prints the form (keeps the name and email the user typed)
    private void showForm(HttpServletResponse response, String error, String name, String email)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(Layout.top("Register", "login.css?v=3"));
        out.println("<div class='form-box'>");
        out.println("<h2 class='title'>Create Account</h2>");
        if (!error.equals("")) {
            out.println("<p class='msg error'>" + Layout.esc(error) + "</p>");
        }
        out.println("<form method='post' action='register' id='registerForm'>");
        out.println("<label for='name'>Name</label>");
        out.println("<input type='text' id='name' name='name' autocomplete='name' value='" + Layout.esc(name) + "' required>");
        out.println("<p class='field-msg' data-for='name'></p>");
        out.println("<label for='email'>Email</label>");
        out.println("<input type='email' id='email' name='email' autocomplete='email' value='" + Layout.esc(email) + "' required>");
        out.println("<p class='field-msg' data-for='email'></p>");
        out.println("<label for='password'>Password (minimum 6 characters)</label>");
        out.println("<div class='pw-wrap'>");
        out.println("<input type='password' id='password' name='password' autocomplete='new-password' required>");
        out.println("<button type='button' class='pw-toggle' aria-label='Show password'>&#128065;</button>");
        out.println("</div>");
        out.println("<div class='strength' hidden><div class='strength-bar'></div></div>");
        out.println("<p class='strength-text' hidden></p>");
        out.println("<p class='field-msg' data-for='password'></p>");
        out.println("<label for='confirm'>Confirm password</label>");
        out.println("<input type='password' id='confirm' name='confirm' autocomplete='new-password' required>");
        out.println("<p class='field-msg' data-for='confirm'></p>");
        out.println("<button class='btn' type='submit'>Register</button>");
        out.println("</form>");
        out.println("<p>Already have an account? <a href='login'>Login</a></p>");
        out.println("</div>");
        out.println("<script src='login.js'></script>");
        out.println(Layout.bottom());
    }
}
