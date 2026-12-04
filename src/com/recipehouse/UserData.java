package com.recipehouse;

import java.security.MessageDigest;
import java.util.ArrayList;
import javax.servlet.http.HttpSession;

// Our "user table". Users are kept in an ArrayList (lost when Tomcat restarts).
public class UserData {

    private static ArrayList<User> users = new ArrayList<User>();

    // a ready-made account so you can test login immediately
    static {
        users.add(new User("Demo User", "demo@recipehouse.com", hash("demo123")));
    }

    // turns a password into a 64 character SHA-256 code
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));   // each byte as 2 hex letters
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // find a user by email (returns null if not found)
    public static synchronized User findByEmail(String email) {
        for (User u : users) {
            if (u.getEmail().equals(email)) {
                return u;
            }
        }
        return null;
    }

    // add a new user; returns false if the email is already registered
    public static synchronized boolean addUser(User user) {
        if (findByEmail(user.getEmail()) != null) {
            return false;
        }
        users.add(user);
        return true;
    }

    // check email + password; returns the User if correct, otherwise null
    public static synchronized User login(String email, String password) {
        User u = findByEmail(email);
        if (u != null && u.getPasswordHash().equals(hash(password))) {
            return u;
        }
        return null;
    }

    // who is logged in for this session? (null = nobody)
    public static User getLoggedIn(HttpSession session) {
        return (User) session.getAttribute("user");
    }
}
