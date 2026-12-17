package com.complaint.model;

import java.io.Serializable;

/**
 * User model representing authenticated Student, Grievance Officer, or Admin.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String identifier; // Roll number for students, email for staff
    private String fullName;
    private String email;
    private String role;       // "STUDENT", "GRIEVANCE_OFFICER", "ADMIN", "DEAN"
    private String department;

    public User() {}

    public User(int id, String identifier, String fullName, String email, String role, String department) {
        this.id = id;
        this.identifier = identifier;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.department = department;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
