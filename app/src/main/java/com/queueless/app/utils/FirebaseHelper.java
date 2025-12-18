package com.queueless.app.utils;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.model.Feedback;
import com.queueless.app.model.Notification;
import com.queueless.app.model.QueueToken;
import com.queueless.app.model.Service;
import com.queueless.app.model.ServiceCenter;
import com.queueless.app.model.User;
import com.queueless.app.model.UserToken;

import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {
    
    private static FirebaseHelper instance;
    private final FirebaseAuth mAuth;
    private final DatabaseReference mDatabase;
    
    private FirebaseHelper() {
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
    }
    
    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }
    
    public FirebaseAuth getAuth() {
        return mAuth;
    }
    
    public DatabaseReference getDatabase() {
        return mDatabase;
    }
    
    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }
    
    public String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }
    
    public DatabaseReference getUsersRef() {
        return mDatabase.child(Constants.DB_USERS);
    }
    
    public DatabaseReference getServiceCentersRef() {
        return mDatabase.child(Constants.DB_SERVICE_CENTERS);
    }
    
    public DatabaseReference getServicesRef() {
        return mDatabase.child(Constants.DB_SERVICES);
    }
    
    public DatabaseReference getQueuesRef() {
        return mDatabase.child(Constants.DB_QUEUES);
    }
    
    public DatabaseReference getUserTokensRef() {
        return mDatabase.child(Constants.DB_USER_TOKENS);
    }
    
    // Alias for getUserTokensRef for convenience
    public DatabaseReference getTokensRef() {
        return getUserTokensRef();
    }
    
    public DatabaseReference getNotificationsRef() {
        return mDatabase.child(Constants.DB_NOTIFICATIONS);
    }
    
    public DatabaseReference getFeedbackRef() {
        return mDatabase.child(Constants.DB_FEEDBACK);
    }
    
    public void createUser(User user, OnCompleteListener<Void> listener) {
        getUsersRef().child(user.getUid()).setValue(user).addOnCompleteListener(listener);
    }
    
    public void getUser(String uid, ValueEventListener listener) {
        getUsersRef().child(uid).addListenerForSingleValueEvent(listener);
    }
    
    public void updateUser(String uid, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        getUsersRef().child(uid).updateChildren(updates).addOnCompleteListener(listener);
    }
    
    public void createServiceCenter(ServiceCenter center, OnCompleteListener<Void> listener) {
        String centerId = getServiceCentersRef().push().getKey();
        if (centerId != null) {
            center.setCenterId(centerId);
            getServiceCentersRef().child(centerId).setValue(center).addOnCompleteListener(listener);
        }
    }
    
    public void updateServiceCenter(ServiceCenter center, OnCompleteListener<Void> listener) {
        getServiceCentersRef().child(center.getCenterId()).setValue(center).addOnCompleteListener(listener);
    }
    
    public void deleteServiceCenter(String centerId, OnCompleteListener<Void> listener) {
        getServiceCentersRef().child(centerId).removeValue().addOnCompleteListener(listener);
    }
    
    public void getServiceCenters(ValueEventListener listener) {
        getServiceCentersRef().addValueEventListener(listener);
    }
    
    public void getActiveServiceCenters(ValueEventListener listener) {
        getServiceCentersRef().orderByChild("active").equalTo(true).addValueEventListener(listener);
    }
    
    public void createService(Service service, OnCompleteListener<Void> listener) {
        String serviceId = getServicesRef().child(service.getCenterId()).push().getKey();
        if (serviceId != null) {
            service.setServiceId(serviceId);
            getServicesRef().child(service.getCenterId()).child(serviceId).setValue(service)
                    .addOnCompleteListener(listener);
        }
    }
    
    public void updateService(Service service, OnCompleteListener<Void> listener) {
        getServicesRef().child(service.getCenterId()).child(service.getServiceId())
                .setValue(service).addOnCompleteListener(listener);
    }
    
    public void deleteService(String centerId, String serviceId, OnCompleteListener<Void> listener) {
        getServicesRef().child(centerId).child(serviceId).removeValue().addOnCompleteListener(listener);
    }
    
    public void getServices(String centerId, ValueEventListener listener) {
        getServicesRef().child(centerId).addValueEventListener(listener);
    }
    
    public void getActiveServices(String centerId, ValueEventListener listener) {
        getServicesRef().child(centerId).orderByChild("active").equalTo(true).addValueEventListener(listener);
    }
    
    public void bookToken(String centerId, String serviceId, String centerName, String serviceName, 
                          int avgTime, TokenBookingCallback callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError("User not logged in");
            return;
        }
        
        DatabaseReference queueRef = getQueuesRef().child(centerId).child(serviceId);
        DatabaseReference tokenCountRef = queueRef.child("tokenCount");
        
        tokenCountRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer currentCount = currentData.getValue(Integer.class);
                if (currentCount == null) {
                    currentCount = 0;
                }
                currentData.setValue(currentCount + 1);
                return Transaction.success(currentData);
            }
            
            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                if (error != null) {
                    callback.onError(error.getMessage());
                    return;
                }
                
                if (committed && snapshot != null) {
                    Integer tokenNumberValue = snapshot.getValue(Integer.class);
                    if (tokenNumberValue == null) tokenNumberValue = 1;
                    final int tokenNumber = tokenNumberValue;
                    
                    final String tokenId = queueRef.child("tokens").push().getKey();
                    if (tokenId == null) {
                        callback.onError("Failed to generate token ID");
                        return;
                    }
                    
                    final long timestamp = System.currentTimeMillis();
                    
                    QueueToken queueToken = new QueueToken(tokenId, userId, centerId, serviceId,
                            centerName, serviceName, tokenNumber, Constants.STATUS_WAITING, timestamp);
                    
                    queueRef.child("tokens").child(tokenId).setValue(queueToken);
                    
                    // Also update currentToken to match tokenCount for queue management
                    queueRef.child("currentToken").setValue(tokenNumber);
                    
                    countWaitingTokens(centerId, serviceId, tokenNumber, avgTime, new WaitingCountCallback() {
                        @Override
                        public void onSuccess(int waitingCount, long estimatedWait) {
                            UserToken userToken = new UserToken(tokenId, centerId, serviceId, centerName, 
                                    serviceName, tokenNumber, Constants.STATUS_WAITING, estimatedWait, timestamp);
                            getUserTokensRef().child(userId).child(tokenId).setValue(userToken);
                            
                            incrementUserBookings(userId);
                            
                            sendNotification(userId, "Token #" + tokenNumber + " booked for " + serviceName + 
                                    " at " + centerName + ". Estimated wait: " + estimatedWait + " min.");
                            
                            callback.onSuccess(tokenId, tokenNumber, estimatedWait);
                        }
                        
                        @Override
                        public void onError(String errorMessage) {
                            UserToken userToken = new UserToken(tokenId, centerId, serviceId, centerName,
                                    serviceName, tokenNumber, Constants.STATUS_WAITING, 0, timestamp);
                            getUserTokensRef().child(userId).child(tokenId).setValue(userToken);
                            callback.onSuccess(tokenId, tokenNumber, 0);
                        }
                    });
                }
            }
        });
    }
    
    private void countWaitingTokens(String centerId, String serviceId, int myTokenNumber, 
                                    int avgTime, WaitingCountCallback callback) {
        getQueuesRef().child(centerId).child(serviceId).child("tokens")
                .orderByChild("status").equalTo(Constants.STATUS_WAITING)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int waitingCount = 0;
                        for (DataSnapshot child : snapshot.getChildren()) {
                            QueueToken token = child.getValue(QueueToken.class);
                            if (token != null && token.getTokenNumber() < myTokenNumber) {
                                waitingCount++;
                            }
                        }
                        long estimatedWait = (long) waitingCount * avgTime;
                        callback.onSuccess(waitingCount, estimatedWait);
                    }
                    
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }
    
    private void incrementUserBookings(String userId) {
        getUsersRef().child(userId).child("totalBookings")
                .runTransaction(new Transaction.Handler() {
                    @NonNull
                    @Override
                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                        Integer count = currentData.getValue(Integer.class);
                        if (count == null) count = 0;
                        currentData.setValue(count + 1);
                        return Transaction.success(currentData);
                    }
                    
                    @Override
                    public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                    }
                });
    }
    
    public void cancelToken(String centerId, String serviceId, String tokenId, OnCompleteListener<Void> listener) {
        String userId = getCurrentUserId();
        if (userId == null) return;
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Constants.STATUS_CANCELLED);
        
        getQueuesRef().child(centerId).child(serviceId).child("tokens").child(tokenId)
                .updateChildren(updates);
        
        getUserTokensRef().child(userId).child(tokenId).updateChildren(updates)
                .addOnCompleteListener(listener);
        
        incrementQueueStat(centerId, serviceId, "totalCancelled");
        
        sendNotification(userId, "Your token has been cancelled.");
    }
    
    public void callNextToken(String centerId, String serviceId, CallNextCallback callback) {
        getQueuesRef().child(centerId).child(serviceId).child("tokens")
                .orderByChild("status").equalTo(Constants.STATUS_WAITING)
                .limitToFirst(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            callback.onNoTokens();
                            return;
                        }
                        
                        for (DataSnapshot child : snapshot.getChildren()) {
                            QueueToken token = child.getValue(QueueToken.class);
                            if (token != null) {
                                Map<String, Object> updates = new HashMap<>();
                                updates.put("status", Constants.STATUS_SERVING);
                                
                                getQueuesRef().child(centerId).child(serviceId).child("tokens")
                                        .child(token.getTokenId()).updateChildren(updates);
                                
                                getUserTokensRef().child(token.getUserId()).child(token.getTokenId())
                                        .updateChildren(updates);
                                
                                getQueuesRef().child(centerId).child(serviceId)
                                        .child("currentToken").setValue(token.getTokenNumber());
                                
                                sendNotification(token.getUserId(), 
                                        "Token #" + token.getTokenNumber() + " is now being served. Please proceed.");
                                
                                callback.onSuccess(token);
                                return;
                            }
                        }
                    }
                    
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }
    
    public void markTokenServed(String centerId, String serviceId, String tokenId, 
                                String userId, OnCompleteListener<Void> listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Constants.STATUS_SERVED);
        
        getQueuesRef().child(centerId).child(serviceId).child("tokens").child(tokenId)
                .updateChildren(updates);
        
        getUserTokensRef().child(userId).child(tokenId).updateChildren(updates)
                .addOnCompleteListener(listener);
        
        incrementQueueStat(centerId, serviceId, "totalServed");
        
        sendNotification(userId, "Your service has been completed. Thank you for using QueueLess!");
    }
    
    public void cancelTokenAdmin(String centerId, String serviceId, String tokenId, 
                                 String userId, OnCompleteListener<Void> listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Constants.STATUS_CANCELLED);
        
        getQueuesRef().child(centerId).child(serviceId).child("tokens").child(tokenId)
                .updateChildren(updates);
        
        getUserTokensRef().child(userId).child(tokenId).updateChildren(updates)
                .addOnCompleteListener(listener);
        
        incrementQueueStat(centerId, serviceId, "totalCancelled");
        
        sendNotification(userId, "Your token has been cancelled by the administrator.");
    }
    
    private void incrementQueueStat(String centerId, String serviceId, String statName) {
        DatabaseReference statRef = getQueuesRef().child(centerId).child(serviceId).child(statName);
        statRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer count = currentData.getValue(Integer.class);
                if (count == null) count = 0;
                currentData.setValue(count + 1);
                return Transaction.success(currentData);
            }
            
            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
            }
        });
    }
    
    public void getUserTokens(String userId, ValueEventListener listener) {
        getUserTokensRef().child(userId).orderByChild("timestamp").addValueEventListener(listener);
    }
    
    public void getActiveUserTokens(String userId, ValueEventListener listener) {
        getUserTokensRef().child(userId).addValueEventListener(listener);
    }
    
    public void getQueueTokens(String centerId, String serviceId, ValueEventListener listener) {
        getQueuesRef().child(centerId).child(serviceId).child("tokens").addValueEventListener(listener);
    }
    
    public void getWaitingTokens(String centerId, String serviceId, ValueEventListener listener) {
        getQueuesRef().child(centerId).child(serviceId).child("tokens")
                .orderByChild("status").equalTo(Constants.STATUS_WAITING)
                .addValueEventListener(listener);
    }
    
    public void getServingToken(String centerId, String serviceId, ValueEventListener listener) {
        getQueuesRef().child(centerId).child(serviceId).child("tokens")
                .orderByChild("status").equalTo(Constants.STATUS_SERVING)
                .addValueEventListener(listener);
    }
    
    public void getCurrentToken(String centerId, String serviceId, ValueEventListener listener) {
        getQueuesRef().child(centerId).child(serviceId).child("currentToken")
                .addValueEventListener(listener);
    }
    
    public void getQueueStats(String centerId, String serviceId, ValueEventListener listener) {
        getQueuesRef().child(centerId).child(serviceId).addValueEventListener(listener);
    }
    
    public void sendNotification(String userId, String message) {
        String notificationId = getNotificationsRef().child(userId).push().getKey();
        if (notificationId != null) {
            Notification notification = new Notification(notificationId, userId, message, 
                    System.currentTimeMillis(), false);
            getNotificationsRef().child(userId).child(notificationId).setValue(notification);
        }
    }
    
    public void getUserNotifications(String userId, ValueEventListener listener) {
        getNotificationsRef().child(userId).orderByChild("timestamp").addValueEventListener(listener);
    }
    
    public void markNotificationRead(String userId, String notificationId, OnCompleteListener<Void> listener) {
        getNotificationsRef().child(userId).child(notificationId).child("read")
                .setValue(true).addOnCompleteListener(listener);
    }
    
    public void markAllNotificationsRead(String userId, OnCompleteListener<Void> listener) {
        getNotificationsRef().child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Object> updates = new HashMap<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    updates.put(child.getKey() + "/read", true);
                }
                if (!updates.isEmpty()) {
                    getNotificationsRef().child(userId).updateChildren(updates).addOnCompleteListener(listener);
                } else {
                    listener.onComplete(null);
                }
            }
            
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
    
    public void submitFeedback(String message, int rating, OnCompleteListener<Void> listener) {
        String userId = getCurrentUserId();
        if (userId == null) return;
        
        String feedbackId = getFeedbackRef().child(userId).push().getKey();
        if (feedbackId != null) {
            Feedback feedback = new Feedback(feedbackId, userId, message, rating, System.currentTimeMillis());
            getFeedbackRef().child(userId).child(feedbackId).setValue(feedback).addOnCompleteListener(listener);
        }
    }
    
    public void signOut() {
        mAuth.signOut();
    }
    
    public interface TokenBookingCallback {
        void onSuccess(String tokenId, int tokenNumber, long estimatedWait);
        void onError(String errorMessage);
    }
    
    public interface WaitingCountCallback {
        void onSuccess(int waitingCount, long estimatedWait);
        void onError(String errorMessage);
    }
    
    public interface CallNextCallback {
        void onSuccess(QueueToken token);
        void onNoTokens();
        void onError(String errorMessage);
    }
}
