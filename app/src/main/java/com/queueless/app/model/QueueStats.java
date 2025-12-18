package com.queueless.app.model;

public class QueueStats {
    private int currentToken;
    private int totalServed;
    private int totalCancelled;
    private int totalWaiting;
    private long avgServiceTime;

    public QueueStats() {
    }

    public QueueStats(int currentToken, int totalServed, int totalCancelled, int totalWaiting, long avgServiceTime) {
        this.currentToken = currentToken;
        this.totalServed = totalServed;
        this.totalCancelled = totalCancelled;
        this.totalWaiting = totalWaiting;
        this.avgServiceTime = avgServiceTime;
    }

    public int getCurrentToken() {
        return currentToken;
    }

    public void setCurrentToken(int currentToken) {
        this.currentToken = currentToken;
    }

    public int getTotalServed() {
        return totalServed;
    }

    public void setTotalServed(int totalServed) {
        this.totalServed = totalServed;
    }

    public int getTotalCancelled() {
        return totalCancelled;
    }

    public void setTotalCancelled(int totalCancelled) {
        this.totalCancelled = totalCancelled;
    }

    public int getTotalWaiting() {
        return totalWaiting;
    }

    public void setTotalWaiting(int totalWaiting) {
        this.totalWaiting = totalWaiting;
    }

    public long getAvgServiceTime() {
        return avgServiceTime;
    }

    public void setAvgServiceTime(long avgServiceTime) {
        this.avgServiceTime = avgServiceTime;
    }
}
