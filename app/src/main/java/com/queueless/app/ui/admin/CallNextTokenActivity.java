package com.queueless.app.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.adapter.ServiceAdapter;
import com.queueless.app.model.Service;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class CallNextTokenActivity extends AppCompatActivity implements ServiceAdapter.OnServiceClickListener {

    private TextView tvCenterName, tvTokenNumber, tvWaitingCount, tvServedCount;
    private MaterialButton btnCallNext, btnMarkServed, btnNoShow;
    private RecyclerView rvServices;
    private MaterialCardView cardNowServing;
    private CircularProgressIndicator progressIndicator;
    private View serviceSelector;

    private ServiceAdapter serviceAdapter;
    private List<Service> serviceList;
    private FirebaseHelper firebaseHelper;
    private ValueEventListener queueListener;
    private ValueEventListener servicesListener;

    private String centerId;
    private String centerName;
    private String selectedServiceId;
    private String selectedServiceName;
    private int currentServingToken = 0;
    private int currentTotalTokens = 0;
    private int servedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_next_token);

        firebaseHelper = FirebaseHelper.getInstance();

        // Get center info from intent
        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);

        if (centerId == null) {
            Toast.makeText(this, R.string.error_no_center, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupServiceSelector();
        loadServices();
    }

    private void initViews() {
        tvCenterName = findViewById(R.id.tvCenterName);
        tvTokenNumber = findViewById(R.id.tvTokenNumber);
        tvWaitingCount = findViewById(R.id.tvWaitingCount);
        tvServedCount = findViewById(R.id.tvServedCount);
        btnCallNext = findViewById(R.id.btnCallNext);
        btnMarkServed = findViewById(R.id.btnMarkServed);
        btnNoShow = findViewById(R.id.btnNoShow);
        rvServices = findViewById(R.id.rvServices);
        cardNowServing = findViewById(R.id.cardNowServing);
        progressIndicator = findViewById(R.id.progressIndicator);
        serviceSelector = findViewById(R.id.serviceSelector);

        tvCenterName.setText(centerName != null ? centerName : getString(R.string.service_center));

        // Initially hide the queue controls
        cardNowServing.setVisibility(View.GONE);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.call_next);
        }
    }

    private void setupServiceSelector() {
        serviceList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(serviceList, this);
        rvServices.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvServices.setAdapter(serviceAdapter);
    }

    private void loadServices() {
        progressIndicator.setVisibility(View.VISIBLE);

        servicesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                serviceList.clear();
                for (DataSnapshot serviceSnapshot : snapshot.getChildren()) {
                    Service service = serviceSnapshot.getValue(Service.class);
                    if (service != null && service.isActive()) {
                        // Ensure service ID is set from snapshot key if not present
                        if (service.getId() == null) {
                            service.setId(serviceSnapshot.getKey());
                        }
                        serviceList.add(service);
                    }
                }
                serviceAdapter.notifyDataSetChanged();
                progressIndicator.setVisibility(View.GONE);

                // Auto-select first service if available
                if (!serviceList.isEmpty() && selectedServiceId == null) {
                    onServiceClick(serviceList.get(0));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressIndicator.setVisibility(View.GONE);
                Toast.makeText(CallNextTokenActivity.this, R.string.error_loading_services, Toast.LENGTH_SHORT).show();
            }
        };

        firebaseHelper.getServicesRef().child(centerId).addValueEventListener(servicesListener);
    }

    @Override
    public void onServiceClick(Service service) {
        selectedServiceId = service.getId();
        selectedServiceName = service.getName();

        // Show queue controls
        cardNowServing.setVisibility(View.VISIBLE);

        // Start listening to queue updates
        listenToQueueUpdates();

        // Setup button listeners
        setupButtonListeners();
    }

    private void listenToQueueUpdates() {
        if (queueListener != null && selectedServiceId != null) {
            firebaseHelper.getQueuesRef().child(centerId).child(selectedServiceId).removeEventListener(queueListener);
        }

        queueListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer servingToken = snapshot.child("servingToken").getValue(Integer.class);
                Integer totalTokens = snapshot.child("currentToken").getValue(Integer.class);
                Integer served = snapshot.child("servedCount").getValue(Integer.class);

                currentServingToken = servingToken != null ? servingToken : 0;
                currentTotalTokens = totalTokens != null ? totalTokens : 0;
                servedCount = served != null ? served : 0;

                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CallNextTokenActivity.this, R.string.error_loading_data, Toast.LENGTH_SHORT).show();
            }
        };

        firebaseHelper.getQueuesRef().child(centerId).child(selectedServiceId).addValueEventListener(queueListener);
    }

    private void updateUI() {
        if (currentServingToken > 0) {
            tvTokenNumber.setText(String.format("#%03d", currentServingToken));
        } else {
            tvTokenNumber.setText("---");
        }

        int waitingCount = Math.max(0, currentTotalTokens - currentServingToken);
        tvWaitingCount.setText(String.valueOf(waitingCount));
        tvServedCount.setText(String.valueOf(servedCount));

        // Enable/disable buttons based on queue state
        btnCallNext.setEnabled(currentTotalTokens > currentServingToken);
        btnMarkServed.setEnabled(currentServingToken > 0);
        btnNoShow.setEnabled(currentServingToken > 0);
    }

    private void setupButtonListeners() {
        btnCallNext.setOnClickListener(v -> callNextToken());
        btnMarkServed.setOnClickListener(v -> markTokenServed());
        btnNoShow.setOnClickListener(v -> markNoShow());
    }

    private void callNextToken() {
        if (selectedServiceId == null) return;

        int nextToken = currentServingToken + 1;

        firebaseHelper.getQueuesRef().child(centerId).child(selectedServiceId)
                .child("servingToken").setValue(nextToken)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, getString(R.string.calling_token, nextToken), Toast.LENGTH_SHORT).show();
                    // Send notification to user (would be implemented with FCM)
                    sendTokenNotification(nextToken);
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, R.string.error_calling_token, Toast.LENGTH_SHORT).show());
    }

    private void markTokenServed() {
        if (selectedServiceId == null) return;

        firebaseHelper.getQueuesRef().child(centerId).child(selectedServiceId)
                .child("servedCount").setValue(servedCount + 1)
                .addOnSuccessListener(aVoid -> 
                    Toast.makeText(this, R.string.token_marked_served, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> 
                    Toast.makeText(this, R.string.error_marking_served, Toast.LENGTH_SHORT).show());
    }

    private void markNoShow() {
        if (selectedServiceId == null) return;

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.mark_no_show)
                .setMessage(getString(R.string.mark_no_show_confirmation, currentServingToken))
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    // Just call next without incrementing served count
                    callNextToken();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void sendTokenNotification(int tokenNumber) {
        // In a real app, this would trigger FCM notification to the user
        // For now, we just update the token status in database
        firebaseHelper.getTokensRef().orderByChild("tokenNumber").equalTo(tokenNumber)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot tokenSnapshot : snapshot.getChildren()) {
                            tokenSnapshot.getRef().child("status").setValue(Constants.TOKEN_STATUS_CALLED);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queueListener != null && selectedServiceId != null) {
            firebaseHelper.getQueuesRef().child(centerId).child(selectedServiceId).removeEventListener(queueListener);
        }
        if (servicesListener != null) {
            firebaseHelper.getServicesRef().child(centerId).removeEventListener(servicesListener);
        }
    }
}
