package com.example.sinavsorulari;

public class Admin extends User {

    private String adminCode;

    public Admin(String username, String password, String fullName,
                 String email, String adminCode) {
        super(username, password, fullName, email);
        this.adminCode = adminCode;
    }

    public String getAdminCode() {
        return adminCode;
    }

    public void setAdminCode(String c) {
        this.adminCode = c;
    }

    @Override
    public String toString() {
        return "[ADMIN] " + getFullName() + " (" + getUsername() + ")";
    }

}
