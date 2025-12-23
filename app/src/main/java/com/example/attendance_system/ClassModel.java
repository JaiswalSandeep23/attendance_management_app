package com.example.attendance_system;

public class ClassModel {
    private int id;
    private String className;
    private int userId;

    // Constructor
    public ClassModel() { }

    public ClassModel(int id, String className, int userId) {
        this.id = id;
        this.className = className;
        this.userId = userId;
    }



    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}

