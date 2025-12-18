package com.queueless.app.ui.user;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.UserToken;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

public class LiveQueueStatusActivity extends AppCompatActivity {

    private String tokenId, centerId, serviceId, centerName, serviceName;
    private String myTokenNumber;
    private int myTokenNumberInt;
    private TextView tvCurrentServing, tvMyToken, tvStatusMessage, tvCenterName, tvServiceName;
    private TextView tvPeopleAhead, tvEstimatedTime;
    private CircularProgressIndicator progressIndicator;
    private MaterialButton btnCancelToken;
    private FirebaseHelper firebaseHelper;
    private ValueEventListener queueListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_queue_status);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.live_queue_status);
        }

        firebaseHelper = FirebaseHelper.getInstance();

        tokenId = getIntent().getStringExtra(Constants.EXTRA_TOKEN_ID);
        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        serviceId = getIntent().getStringExtra(Constants.EXTRA_SERVICE_ID);
        myTokenNumberInt = getIntent().getIntExtra(Constants.EXTRA_TOKEN_NUMBER, 0);
        myTokenNumber = String.format("%03d", myTokenNumberInt);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);
        serviceName = getIntent().getStringExtra(Constants.EXTRA_SERVICE_NAME);

        initViews();
        
        if (tokenId != null) {
            loadTokenDetails();
        }
        
        if (centerId != null && serviceId != null) {
            listenToQueueUpdates();
        }
    }

    private void initViews() {
        tvCurrentServing = findViewById(R.id.tvCurrentServing);
        tvMyToken = findViewById(R.id.tvMyToken);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        tvCenterName = findViewById(R.id.tvCenterName);
        tvServiceName = findViewById(R.id.tvServiceName);
        tvPeopleAhead = findViewById(R.id.tvPeopleAhead);
        tvEstimatedTime = findViewById(R.id.tvEstimatedTime);
        progressIndicator = findViewById(R.id.progressIndicator);
        btnCancelToken = findViewById(R.id.btnCancelToken);

        tvMyToken.setText("#" + myTokenNumber);
        if (centerName != null) tvCenterName.setText(centerName);
        if (serviceName != null) tvServiceName.setText(serviceName);

        btnCancelToken.setOnClickListener(v -> cancelToken());
    }

    private void loadTokenDetails() {
        firebaseHelper.getUserTokensRef()
                .child(com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child(tokenId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        UserToken token = snapshot.getValue(UserToken.class);
                        if (token != null) {
                            centerId = token.getCenterId();
                            serviceId = token.getServiceId();
                            myTokenNumber = token.getTokenNumber();
                            try {
                                myTokenNumberInt = Integer.parseInt(myTokenNumber.replaceAll("[^0-9]", ""));
                            } catch (NumberFormatException e) {
                                myTokenNumberInt = 0;
                            }
                            centerName = token.getCenterName();
                            serviceName = token.getServiceName();
                            
                            tvMyToken.setText("#" + myTokenNumber);
                            tvCenterName.setText(centerName);
                            tvServiceName.setText(serviceName);
                            
                            listenToQueueUpdates();
                            checkTokenStatus(token.getStatus());
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void checkTokenStatus(String status) {
        if (Constants.STATUS_SERVED.equals(status)) {
            updateUIForServed();
        } else if (Constants.STATUS_CANCELLED.equals(status)) {
            updateUIForCancelled();
        }
    }

    private void listenToQueueUpdates() {
        if (centerId == null || serviceId == null) return;

        queueListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer servingToken = snapshot.child("servingToken").getValue(Integer.class);
                int serving = servingToken != null ? servingToken : 0;
                
                tvCurrentServing.setText(String.format("#%03d", serving));

                if (serving < myTokenNumberInt) {
                    int diff = myTokenNumberInt - serving;
                    tvPeopleAhead.setText(String.valueOf(diff));
                    tvStatusMessage.setText(getString(R.string.please_wait));
                    tvStatusMessage.setTextColor(ContextCompat.getColor(LiveQueueStatusActivity.this, 
                            R.color.waiting_yellow));
                    
                    // Estimate: 3 minutes per person
                    int estimatedMinutes = diff * 3;
                    if (estimatedMinutes > 60) {
                        tvEstimatedTime.setText(String.format("%d hr %d min", 
                                estimatedMinutes / 60, estimatedMinutes % 60));
                    } else {
                        tvEstimatedTime.setText(String.format("%d min", estimatedMinutes));
                    }
                    
                    progressIndicator.setProgress(Math.min(90, 100 - (diff * 10)));
                    btnCancelToken.setEnabled(true);
                    
                } else if (serving == myTokenNumberInt) {
                    tvPeopleAhead.setText("0");
                    tvEstimatedTime.setText(getString(R.string.now));
                    tvStatusMessage.setText(getString(R.string.your_turn));
                    tvStatusMessage.setTextColor(ContextCompat.getColor(LiveQueueStatusActivity.this, 
                            R.color.serving_green));
                    progressIndicator.setProgress(100);
                    btnCancelToken.setEnabled(false);
                    
                } else {
                    updateUIForServed();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        firebaseHelper.getQueuesRef().child(centerId).child(serviceId)
                .addValueEventListener(queueListener);
    }

    private void updateUIForServed() {
        tvPeopleAhead.setText("-");
        tvEstimatedTime.setText("-");
        tvStatusMessage.setText(getString(R.string.turn_passed));
        tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.serving_green));
        progressIndicator.setProgress(100);
        btnCancelToken.setEnabled(false);
        btnCancelToken.setText(R.string.completed);
    }

    private void updateUIForCancelled() {
        tvPeopleAhead.setText("-");
        tvEstimatedTime.setText("-");
        tvStatusMessage.setText(getString(R.string.token_cancelled));
        tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.cancelled_red));
        progressIndicator.setProgress(0);
        btnCancelToken.setEnabled(false);
        btnCancelToken.setText(R.string.cancelled);
    }

    private void cancelToken() {
        if (tokenId == null) return;
        
        firebaseHelper.cancelToken(centerId, serviceId, tokenId, task -> {
            if (task.isSuccessful()) {
                updateUIForCancelled();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queueListener != null && centerId != null && serviceId != null) {
            firebaseHelper.getQueuesRef().child(centerId).child(serviceId)
                    .removeEventListener(queueListener);
        }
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
