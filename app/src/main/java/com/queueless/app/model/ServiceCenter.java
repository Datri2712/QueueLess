package com.queueless.app.model;

public class ServiceCenter {
    private String id;
    private String centerId;
    private String name;
    private String location;
    private String description;
    private String address;
    private String phone;
    private String email;
    private String adminId;
    private boolean active;
    private long createdAt;
    private long updatedAt;

    public ServiceCenter() {
    }

    public ServiceCenter(String centerId, String name, String location, boolean active) {
        this.id = centerId;
        this.centerId = centerId;
        this.name = name;
        this.location = location;
        this.active = active;
    }

    public String getId() {
        return id != null ? id : centerId;
    }

    public void setId(String id) {
        this.id = id;
        this.centerId = id;
    }

    public String getCenterId() {
        return centerId != null ? centerId : id;
    }

    public void setCenterId(String centerId) {
        this.centerId = centerId;
        this.id = centerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
