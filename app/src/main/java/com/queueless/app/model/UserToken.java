package com.queueless.app.model;

public class UserToken {
    private String tokenId;
    private String userId;
    private String centerId;
    private String serviceId;
    private String centerName;
    private String serviceName;
    private String tokenNumber; // Changed to String for flexible formatting like "A-045"
    private String status;
    private long estimatedWait;
    private long timestamp;
    private long servedTime;
    private int positionInQueue;

    public UserToken() {
    }

    // Full constructor with userId
    public UserToken(String tokenId, String userId, String centerId, String serviceId, String centerName, 
                     String serviceName, String tokenNumber, String status, long estimatedWait, long timestamp) {
        this.tokenId = tokenId;
        this.userId = userId;
        this.centerId = centerId;
        this.serviceId = serviceId;
        this.centerName = centerName;
        this.serviceName = serviceName;
        this.tokenNumber = tokenNumber;
        this.status = status;
        this.estimatedWait = estimatedWait;
        this.timestamp = timestamp;
    }

    // Constructor without userId (for backward compatibility)
    public UserToken(String tokenId, String centerId, String serviceId, String centerName, 
                     String serviceName, int tokenNumber, String status, long estimatedWait, long timestamp) {
        this.tokenId = tokenId;
        this.centerId = centerId;
        this.serviceId = serviceId;
        this.centerName = centerName;
        this.serviceName = serviceName;
        this.tokenNumber = String.format("%03d", tokenNumber);
        this.status = status;
        this.estimatedWait = estimatedWait;
        this.timestamp = timestamp;
    }

    // Constructor with String tokenNumber (without userId)
    public UserToken(String tokenId, String centerId, String serviceId, String centerName, 
                     String serviceName, String tokenNumber, String status, long estimatedWait, long timestamp) {
        this.tokenId = tokenId;
        this.centerId = centerId;
        this.serviceId = serviceId;
        this.centerName = centerName;
        this.serviceName = serviceName;
        this.tokenNumber = tokenNumber;
        this.status = status;
        this.estimatedWait = estimatedWait;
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

    public String getTokenNumber() {
        return tokenNumber;
    }

    public void setTokenNumber(String tokenNumber) {
        this.tokenNumber = tokenNumber;
    }

    // Helper method for setting numeric token numbers (not a setter)
    public void setTokenNumberFromInt(int tokenNumber) {
        this.tokenNumber = String.format("%03d", tokenNumber);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getEstimatedWait() {
        return estimatedWait;
    }

    public void setEstimatedWait(long estimatedWait) {
        this.estimatedWait = estimatedWait;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getServedTime() {
        return servedTime;
    }

    public void setServedTime(long servedTime) {
        this.servedTime = servedTime;
    }

    public int getPositionInQueue() {
        return positionInQueue;
    }

    public void setPositionInQueue(int positionInQueue) {
        this.positionInQueue = positionInQueue;
    }

    public boolean isActive() {
        return "waiting".equals(status) || "serving".equals(status);
    }

    // Display format for token number
    public String getDisplayTokenNumber() {
        if (tokenNumber != null && !tokenNumber.contains("-")) {
            return "A-" + tokenNumber;
        }
        return tokenNumber;
    }
}
