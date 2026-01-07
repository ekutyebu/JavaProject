package com.iuc.manager.model;

public class User {
    private int id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String faculty;
    private Role role;
    private double hourlyRate;

    public enum Role {
        SUPER_ADMIN, ADMIN, LECTURER, STUDENT
    }

    public User(int id, String username, String fullName, String email, String phone, String department, String faculty, Role role, double hourlyRate) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.faculty = faculty;
        this.role = role;
        this.hourlyRate = hourlyRate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
}
