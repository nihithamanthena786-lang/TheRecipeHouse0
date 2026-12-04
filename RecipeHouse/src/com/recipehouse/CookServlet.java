package com.recipehouse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// Step-by-step cooking mode for ANY recipe.
//   /cook?id=3   = slideshow made from the steps of recipe 3 (with timers)
// It is opened by the "Start Cooking" button on each recipe page.
// Recipe 1 (Hyderabadi Biryani) has a hand-made page, interact.html, so we send the user there.
@WebServlet("/cook")
public class CookServlet extends HttpServlet {

    // finds a time inside a step, like "20 minutes", "5 to 7 minutes", "1 hour"
    private static final Pattern TIME = Pattern.compile(
        "(\\d+)(?:\\s*(?:to|-)\\s*(\\d+))?\\s*(hours?|hrs?|minutes?|mins?)\\b", Pattern.CASE_INSENSITIVE);

    // returns the number of seconds written in the step, or 0 if the step has no time
    static int secondsIn(String step) {
        Matcher m = TIME.matcher(step);
        if (m.find()) {
            int number = Integer.parseInt(m.group(2) != null ? m.group(2) : m.group(1)); // "5 to 7" -> 7
            boolean hours = m.group(3).toLowerCase().startsWith("h");
            return number * (hours ? 3600 : 60);
        }
        if (step.toLowerCase().contains("a minute")) {
            return 60;
        }
        return 0;
    }

    private static String clock(int seconds) {
        int min = seconds / 60;
        int sec = seconds % 60;
        return (min < 10 ? "0" : "") + min + ":" + (sec < 10 ? "0" : "") + sec;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idText = request.getParameter("id");

        // no id: nothing to cook, go back to the Recipes page
        if (idText == null) {
            response.sendRedirect("TheBook.html");
            return;
        }

        Recipe r = null;
        try {
            r = RecipeData.getById(Integer.parseInt(idText));
        } catch (NumberFormatException e) {
            r = null;
        }

        if (r == null) {
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println(Layout.top("Not found"));
            out.println("<p class='note'>Sorry, recipe not found.</p>");
            out.println("<p><a class='btn' href='TheBook.html'>Back to Recipes</a></p>");
            out.println(Layout.bottom());
            return;
        }

        // the biryani has its own hand-made cooking page
        if (r.getId() == 1) {
            response.sendRedirect("interact.html");
            return;
        }

        showSlideshow(response, r);
    }

    // Optional picture for a slide: pictures/recipe-<id>/<name>.jpg (or .png).
    // If the file is not there, the picture simply stays hidden.
    private static String picture(Recipe r, String name, String alt) {
        return "<img src='pictures/recipe-" + r.getId() + "/" + name + ".jpg' alt='" + Layout.esc(alt) + "' "
            + "onerror=\"if(!this.dataset.t){this.dataset.t=1;this.src=this.src.replace('.jpg','.png');}"
            + "else{this.classList.add('missing');}\">";
    }

    private void showSlideshow(HttpServletResponse response, Recipe r) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(Layout.top("Cook " + r.getName(), "recipeHouse.css"));

        out.println("<div class='hero'>");
        out.println("<div class='cooking-slideshow'>");
        out.println("<div class='slide-track' id='slide-track'>");

        // starting slide: same look as the biryani page (chef picture, recipe name, Let's start)
        out.println("<div class='recipe-slide starting-slide'>");
        out.println("<video src='pictures/chefgreet.mp4' class='chef-animation' autoplay loop muted playsinline "
                + "preload='auto' aria-label='Animated chef' onerror=\"this.classList.add('missing')\"></video>");
        out.println("<h3 class='start-title'>" + Layout.esc(r.getName()) + "</h3>");
        out.println("<button id='start-slideshow'>Let's start &rarr;</button>");
        out.println("</div>");

        // ingredients slide
        out.println("<div class='recipe-slide'>");
        out.println(picture(r, "ingredients", "Ingredients for " + r.getName()));
        out.println("<h3>Gather your ingredients</h3>");
        out.println("<ul class='cook-ingredients'>");
        for (String item : r.getIngredients()) {
            out.println("<li>" + Layout.esc(item) + "</li>");
        }
        out.println("</ul>");
        out.println("</div>");

        // one slide per step (a timer appears when the step mentions a time)
        String[] steps = r.getSteps();
        for (int i = 0; i < steps.length; i++) {
            out.println("<div class='recipe-slide'>");
            out.println(picture(r, "step-" + (i + 1), "Step " + (i + 1) + ": " + steps[i]));
            out.println("<h3>Step " + (i + 1) + " of " + steps.length + "</h3>");
            out.println("<p class='step-text'>" + Layout.esc(steps[i]) + "</p>");

            int seconds = secondsIn(steps[i]);
            if (seconds > 0) {
                out.println("<div class='slide-timer' data-duration='" + seconds + "'>");
                out.println("<h2 class='timer-display'>" + clock(seconds) + "</h2>");
                out.println("<button class='start-timer'>Start</button>");
                out.println("<button class='pause-timer'>Pause</button>");
                out.println("<button class='reset-timer'>Reset</button>");
                out.println("</div>");
            }

            if (i == steps.length - 1) {
                out.println("<p class='finish'>All done. Enjoy your meal!</p>");
                out.println("<a class='btn' href='recipe?id=" + r.getId() + "'>Back to the recipe</a>");
            }
            out.println("</div>");
        }

        out.println("</div>");   // slide-track

        out.println("<div class='slide-controls' id='slide-controls' style='display:none;'>");
        out.println("<button id='previous-slide'>&larr;</button>");
        out.println("<span id='slide-counter'>1 / " + (steps.length + 1) + "</span>");
        out.println("<button id='next-slide'>&rarr;</button>");
        out.println("</div>");

        out.println("</div>");   // cooking-slideshow
        out.println("</div>");   // hero
        out.println("<script src='interact.js'></script>");
        out.println(Layout.bottom());
    }
}
