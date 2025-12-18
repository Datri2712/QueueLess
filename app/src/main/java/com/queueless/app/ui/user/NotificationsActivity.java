package com.queueless.app.ui.user;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.adapter.NotificationAdapter;
import com.queueless.app.model.Notification;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseHelper firebaseHelper;
    private List<Notification> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.notifications);
        }

        firebaseHelper = FirebaseHelper.getInstance();
        notificationList = new ArrayList<>();

        initViews();
        loadNotifications();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(notificationList, notification -> {
            // Mark as read when clicked
            if (!notification.isRead()) {
                markNotificationAsRead(notification.getNotificationId());
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadNotifications() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getNotificationsRef().child(uid)
                .orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        notificationList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Notification notification = data.getValue(Notification.class);
                            if (notification != null) {
                                notificationList.add(notification);
                            }
                        }
                        // Sort by timestamp descending (newest first)
                        Collections.sort(notificationList, (n1, n2) ->
                                Long.compare(n2.getTimestamp(), n1.getTimestamp()));

                        adapter.notifyDataSetChanged();
                        progressBar.setVisibility(View.GONE);

                        if (notificationList.isEmpty()) {
                            tvEmptyState.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        } else {
                            tvEmptyState.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        tvEmptyState.setText(R.string.error_loading_notifications);
                        tvEmptyState.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void markNotificationAsRead(String notificationId) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null || notificationId == null) return;

        firebaseHelper.getNotificationsRef().child(uid).child(notificationId)
                .child("read").setValue(true);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
