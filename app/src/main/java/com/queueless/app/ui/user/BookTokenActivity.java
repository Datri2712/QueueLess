package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.Service;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

public class BookTokenActivity extends AppCompatActivity {

    private String centerId, centerName, serviceId, serviceName;
    private TextView tvCenterName, tvServiceName, tvEstimatedWait, tvCurrentQueue;
    private MaterialButton btnConfirm;
    private ProgressBar progressBar;
    private FirebaseHelper firebaseHelper;
    private int estimatedWaitMinutes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_token);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.book_token);
        }

        firebaseHelper = FirebaseHelper.getInstance();

        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);
        serviceId = getIntent().getStringExtra(Constants.EXTRA_SERVICE_ID);
        serviceName = getIntent().getStringExtra(Constants.EXTRA_SERVICE_NAME);

        initViews();
        loadServiceDetails();
        loadQueueStats();
    }

    private void initViews() {
        tvCenterName = findViewById(R.id.tvCenterName);
        tvServiceName = findViewById(R.id.tvServiceName);
        tvEstimatedWait = findViewById(R.id.tvEstimatedWait);
        tvCurrentQueue = findViewById(R.id.tvCurrentQueue);
        btnConfirm = findViewById(R.id.btnConfirm);
        progressBar = findViewById(R.id.progressBar);

        tvCenterName.setText(centerName);
        tvServiceName.setText(serviceName);

        btnConfirm.setOnClickListener(v -> generateToken());
    }

    private void loadServiceDetails() {
        firebaseHelper.getServicesRef().child(centerId).child(serviceId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Service service = snapshot.getValue(Service.class);
                        if (service != null) {
                            estimatedWaitMinutes = service.getEstimatedWaitMinutes();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadQueueStats() {
        firebaseHelper.getQueuesRef().child(centerId).child(serviceId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer currentToken = snapshot.child("currentToken").getValue(Integer.class);
                        Integer servingToken = snapshot.child("servingToken").getValue(Integer.class);
                        
                        int current = currentToken != null ? currentToken : 0;
                        int serving = servingToken != null ? servingToken : 0;
                        int waitingCount = Math.max(0, current - serving);
                        
                        tvCurrentQueue.setText(String.format(getString(R.string.people_ahead_format), waitingCount));
                        
                        int totalWait = waitingCount * estimatedWaitMinutes;
                        if (totalWait > 60) {
                            tvEstimatedWait.setText(String.format("%d hr %d min", totalWait / 60, totalWait % 60));
                        } else {
                            tvEstimatedWait.setText(String.format("%d min", totalWait));
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void generateToken() {
        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ? 
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        if (userId == null) {
            Toast.makeText(this, R.string.error_not_logged_in, Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnConfirm.setEnabled(false);

        firebaseHelper.bookToken(centerId, serviceId, centerName, serviceName, estimatedWaitMinutes,
                new FirebaseHelper.TokenBookingCallback() {
            @Override
            public void onSuccess(String tokenId, int tokenNumber, long estimatedWait) {
                progressBar.setVisibility(View.GONE);
                Intent intent = new Intent(BookTokenActivity.this, TokenConfirmationActivity.class);
                intent.putExtra(Constants.EXTRA_TOKEN_ID, tokenId);
                intent.putExtra(Constants.EXTRA_TOKEN_NUMBER, tokenNumber);
                intent.putExtra(Constants.EXTRA_CENTER_NAME, centerName);
                intent.putExtra(Constants.EXTRA_SERVICE_NAME, serviceName);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                btnConfirm.setEnabled(true);
                Toast.makeText(BookTokenActivity.this, error, Toast.LENGTH_SHORT).show();
            }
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
}
