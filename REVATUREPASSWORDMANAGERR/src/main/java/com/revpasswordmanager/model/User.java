package com.revpasswordmanager.model;

public class User {

    private int userId;
    private String name;
    private String email;
    private String masterPassword;

    public User(String name, String email, String masterPassword) {
        this.name = name;
        this.email = email;
        this.masterPassword = masterPassword;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMasterPassword() {
        return masterPassword;
    }
}
