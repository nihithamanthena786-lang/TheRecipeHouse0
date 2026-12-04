package com.recipehouse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Favorites now belong to the LOGGED-IN user (stored inside the User object),
// so they are still there after logout and login again.
@WebServlet("/favorite")
public class FavoriteServlet extends HttpServlet {

    // POST = add or remove a recipe
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id;
        try {
            id = Integer.valueOf(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect("TheBook.html");
            return;
        }

        User user = UserData.getLoggedIn(request.getSession());
        if (user == null) {
            // not logged in: login first, then come back to this recipe
            response.sendRedirect("login?next=recipe%3Fid%3D" + id);
            return;
        }

        ArrayList<Integer> favs = user.getFavorites();
        if (favs.contains(id)) {
            favs.remove(id);   // already saved -> remove
        } else {
            favs.add(id);      // not saved -> add
        }
        response.sendRedirect("recipe?id=" + id);
    }

    // GET = show the favorites page (login needed)
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = UserData.getLoggedIn(request.getSession());
        if (user == null) {
            response.sendRedirect("login?next=favorite");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        ArrayList<Integer> favs = user.getFavorites();

        out.println(Layout.top("Favorites"));
        out.println("<h2 class='title'>&#9829; " + Layout.esc(user.getName()) + "'s Favorite Recipes</h2>");
        if (favs.isEmpty()) {
            out.println("<p class='note'>You have not saved any recipe yet.</p>");
        } else {
            out.println("<div class='cards'>");
            for (Integer id : favs) {
                Recipe r = RecipeData.getById(id);
                if (r != null) out.println(Layout.card(r));
            }
            out.println("</div>");
        }
        out.println(Layout.bottom());
    }
}
