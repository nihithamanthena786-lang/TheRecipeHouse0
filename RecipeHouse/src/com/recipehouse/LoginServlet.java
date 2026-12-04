package com.recipehouse;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

// Login page.  GET /login = show the form,  POST /login = check email and password.
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // "next" = the page to open after login. Only simple page names are allowed
    // (so nobody can send the user to another website).
    private String safeNext(String next) {
        if (next == null || !next.matches("[A-Za-z0-9_.?=&-]+")) {
            return "TheRecipe1.html";
        }
        return next;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String next = safeNext(request.getParameter("next"));

        // already logged in? go directly to the next page
        if (UserData.getLoggedIn(request.getSession()) != null) {
            response.sendRedirect(next);
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(Layout.top("Login", "login.css?v=3"));
        out.println("<div class='form-box'>");
        out.println("<h2 class='title'>Login</h2>");

        if (request.getParameter("error") != null) {
            out.println("<p class='msg error'>Wrong email or password. Try again.</p>");
        }
        if (request.getParameter("registered") != null) {
            out.println("<p class='msg ok'>Account created! Please login.</p>");
        }
        if (!next.equals("TheRecipe1.html")) {
            out.println("<p class='msg'>Please login to continue.</p>");
        }

        out.println("<form method='post' action='login' id='loginForm'>");
        out.println("<input type='hidden' name='next' value='" + Layout.esc(next) + "'>");
        out.println("<label for='email'>Email</label>");
        out.println("<input type='email' id='email' name='email' autocomplete='email' required>");
        out.println("<p class='field-msg' data-for='email'></p>");
        out.println("<label for='password'>Password</label>");
        out.println("<div class='pw-wrap'>");
        out.println("<input type='password' id='password' name='password' autocomplete='current-password' required>");
        out.println("<button type='button' class='pw-toggle' aria-label='Show password'>&#128065;</button>");
        out.println("</div>");
        out.println("<p class='caps-warn' hidden>Caps Lock is on</p>");
        out.println("<p class='field-msg' data-for='password'></p>");
        out.println("<label class='remember'><input type='checkbox' id='remember'> Remember my email</label>");
        out.println("<button class='btn' type='submit'>Login</button>");
        out.println("</form>");
        out.println("<button type='button' class='demo-btn' id='demoFill'>Use demo account</button>");
        out.println("<p>New here? <a href='register'>Create an account</a></p>");
        out.println("<p class='hint'>Demo account: demo@recipehouse.com / demo123</p>");
        out.println("</div>");
        out.println("<script src='login.js'></script>");
        out.println(Layout.bottom());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String next = safeNext(request.getParameter("next"));

        if (email == null || password == null) {
            response.sendRedirect("login?error=1");
            return;
        }
        email = email.trim().toLowerCase();

        User user = UserData.login(email, password);
        if (user == null) {
            // wrong details: back to the form with an error message
            String nextParam = next.equals("TheRecipe1.html") ? "" : "&next=" + java.net.URLEncoder.encode(next, "UTF-8");
            response.sendRedirect("login?error=1" + nextParam);
            return;
        }

        // correct: remember the user in the session
        HttpSession session = request.getSession();
        request.changeSessionId();            // new session id after login (safer)
        session.setAttribute("user", user);
        response.sendRedirect(next);
    }
}
