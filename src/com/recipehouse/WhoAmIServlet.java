package com.recipehouse;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

// Tells auth.js who is logged in (name, or empty text if nobody).
// This lets the plain HTML pages show "Logout (Name)" in the navbar.
@WebServlet("/whoami")
public class WhoAmIServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        String name = "";
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = UserData.getLoggedIn(session);
            if (user != null) {
                name = user.getName();
            }
        }
        response.getWriter().print(name);
    }
}
