package com.queueless.app.model;

public class Service {
    private String id;
    private String serviceId;
    private String centerId;
    private String centerName; // Added to store center name for display
    private String name;
    private String description;
    private int avgServiceTime;
    private int avgTime;
    private int maxTokensPerDay;
    private boolean active;
    private long createdAt;
    private long updatedAt;

    public Service() {
    }

    public Service(String serviceId, String centerId, String name, int avgTime) {
        this.id = serviceId;
        this.serviceId = serviceId;
        this.centerId = centerId;
        this.name = name;
        this.avgTime = avgTime;
        this.avgServiceTime = avgTime;
        this.active = true;
        this.maxTokensPerDay = 50;
    }

    public Service(String serviceId, String centerId, String name, int avgTime, boolean active) {
        this.id = serviceId;
        this.serviceId = serviceId;
        this.centerId = centerId;
        this.name = name;
        this.avgTime = avgTime;
        this.avgServiceTime = avgTime;
        this.active = active;
        this.maxTokensPerDay = 50;
    }

    public String getId() {
        return id != null ? id : serviceId;
    }

    public void setId(String id) {
        this.id = id;
        this.serviceId = id;
    }

    public String getServiceId() {
        return serviceId != null ? serviceId : id;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
        this.id = serviceId;
    }

    public String getCenterId() {
        return centerId;
    }

    public void setCenterId(String centerId) {
        this.centerId = centerId;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getAvgServiceTime() {
        return avgServiceTime > 0 ? avgServiceTime : avgTime;
    }

    public void setAvgServiceTime(int avgServiceTime) {
        this.avgServiceTime = avgServiceTime;
        this.avgTime = avgServiceTime;
    }

    public int getAvgTime() {
        return avgTime > 0 ? avgTime : avgServiceTime;
    }

    public void setAvgTime(int avgTime) {
        this.avgTime = avgTime;
        this.avgServiceTime = avgTime;
    }

    public int getMaxTokensPerDay() {
        return maxTokensPerDay > 0 ? maxTokensPerDay : 50;
    }

    public void setMaxTokensPerDay(int maxTokensPerDay) {
        this.maxTokensPerDay = maxTokensPerDay;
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

    // Alias for estimated wait minutes (same as avg service time)
    public int getEstimatedWaitMinutes() {
        return getAvgServiceTime();
    }
}
