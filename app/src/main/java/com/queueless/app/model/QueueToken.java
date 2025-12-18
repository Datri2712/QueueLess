package com.queueless.app.model;

public class QueueToken {
    private String tokenId;
    private String userId;
    private String centerId;
    private String serviceId;
    private String centerName;
    private String serviceName;
    private int tokenNumber;
    private String status; // "waiting", "serving", "served", "cancelled"
    private long timestamp;

    public QueueToken() {
    }

    public QueueToken(String tokenId, String userId, String centerId, String serviceId, String centerName,
            String serviceName, int tokenNumber, String status, long timestamp) {
        this.tokenId = tokenId;
        this.userId = userId;
        this.centerId = centerId;
        this.serviceId = serviceId;
        this.centerName = centerName;
        this.serviceName = serviceName;
        this.tokenNumber = tokenNumber;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCenterId() {
        return centerId;
    }

    public void setCenterId(String centerId) {
        this.centerId = centerId;
    }

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public int getTokenNumber() {
        return tokenNumber;
    }

    public void setTokenNumber(int tokenNumber) {
        this.tokenNumber = tokenNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
