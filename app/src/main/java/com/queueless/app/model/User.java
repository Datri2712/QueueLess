package com.queueless.app.model;

import com.google.firebase.database.PropertyName;

public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String role;
    private long createdAt;
    private int totalBookings;

    public User() {
    }

    public User(String uid, String name, String email, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
        this.totalBookings = 0;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @PropertyName("createdAt")
    public long getCreatedAt() {
        return createdAt;
    }

    @PropertyName("createdAt")
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("totalBookings")
    public int getTotalBookings() {
        return totalBookings;
    }

    @PropertyName("totalBookings")
    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
