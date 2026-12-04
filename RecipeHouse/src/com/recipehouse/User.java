package com.recipehouse;

import java.util.ArrayList;

// Stores ONE registered user.
// We never store the real password, only its SHA-256 hash.
public class User {
    private String name;
    private String email;
    private String passwordHash;
    private ArrayList<Integer> favorites = new ArrayList<Integer>();   // ids of saved recipes

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public ArrayList<Integer> getFavorites() { return favorites; }
}
