[README.md](https://github.com/user-attachments/files/35866257/README.md)
# The Recipe House (Servlet + Tomcat version)

## Folder structure
```
RecipeHouse/
  src/com/recipehouse/   <- Java files (servlets)
  WebContent/            <- HTML, CSS, JS and WEB-INF/web.xml
  build.bat / build.sh   <- compile + copy to Tomcat
```

## Servlets
| URL | Servlet | What it does |
|-----|---------|--------------|
| /search | SearchServlet | search bar + Type/Difficulty filters |
| /recipe?id=1 | RecipeServlet | full recipe page, Start Cooking mode |
| /favorite | FavoriteServlet | save / remove favorites (HttpSession) |
| /cook?id=3 | CookServlet | step-by-step cooking mode with timers (opened by Start Cooking on the recipe page) |
| /random | RandomServlet | "Surprise Me" random recipe |
| /chat | ChatServlet | Chef Bot AI agent |
| /login | LoginServlet | login form (GET) and check password (POST) |
| /register | RegisterServlet | create a new account |
| /logout | LogoutServlet | end the session |
| /whoami | WhoAmIServlet | tells the navbar who is logged in |

## Cooking mode
- `/cook?id=N` builds the slideshow from the steps of recipe N. A timer appears on any step that mentions a time ("cook for 20 minutes", "rest 1 hour").
- Recipe 1 (Hyderabadi Biryani) uses the hand-made page below instead, so it keeps its own pictures and timers.
- New recipes added to RecipeData.java get a cooking page automatically.

## Hand-made cooking page (plain HTML, no servlet)
- `WebContent/interact.html` + `interact.js` + `recipeHouse.css`: step-by-step slideshow with a timer on every step.
- Open it at http://localhost:8080/RecipeHouse/interact.html or click "Start Cooking" on the Hyderabadi Biryani page.
- Pictures go in `WebContent/pictures/` (see the README.txt in that folder for the exact file names).

Other classes: Recipe.java (one recipe), RecipeData.java (all recipes), Layout.java (shared navbar/footer).

## Login system
- Demo account: `demo@recipehouse.com` / `demo123`, or click "Create an account".
- Passwords are stored as SHA-256 hashes (User.java, UserData.java), never as plain text.
- Saving favorites needs login. Favorites are stored inside the User object, so they stay after logout/login.
- Users are kept in an ArrayList, so new accounts disappear when Tomcat restarts (next step: MySQL + JDBC).

## How to run (Tomcat 9)
Quick way: `build_fixed.bat` already has a Tomcat path set. Edit the `TOMCAT_HOME` line if your Tomcat is somewhere else, then double-click it.

1. Install JDK 8+ and Apache Tomcat 9.
2. Open `build.bat`, change TOMCAT_HOME to your Tomcat folder.
3. Double-click `build.bat` (compiles the servlets and copies the project to `webapps/RecipeHouse`).
4. Start Tomcat (`bin\startup.bat`).
5. Open http://localhost:8080/RecipeHouse/

Tomcat 10 or newer: change every `javax.servlet` to `jakarta.servlet` in the Java files and in web.xml use the Jakarta namespace.

## Chef Bot (AI agent)
- Works with no setup using keyword rules (ask "ingredients of egg biryani", "easy recipes", "suggest something").
- For real AI answers from Claude: create an API key at console.anthropic.com, set the Windows environment variable
  `ANTHROPIC_API_KEY`, then restart Tomcat. Never write the key inside your code or upload it to GitHub.
