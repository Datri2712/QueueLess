package com.queueless.app.model;

public class Feedback {
    private String feedbackId;
    private String userId;
    private String message;
    private float rating;
    private long timestamp;

    public Feedback() {
    }

    public Feedback(String feedbackId, String userId, String message, float rating, long timestamp) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.message = message;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
