package com.queueless.app.ui.user;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.queueless.app.R;
import com.queueless.app.model.UserToken;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.DateTimeUtils;
import com.queueless.app.utils.FirebaseHelper;

public class QueueProgressActivity extends AppCompatActivity {

    private TextView tvTokenNumber, tvPeopleAhead, tvEstWaitTime, tvNowServing;
    private TextView tvCenterName, tvServiceName, tvBookedTime;
    private Chip chipStatus;
    private ImageView ivStep1, ivStep2, ivStep3, ivStep4;
    private View line1, line2, line3;
    private MaterialButton btnCancelToken;

    private String tokenId;
    private String centerId;
    private String serviceId;
    private UserToken currentToken;
    private ValueEventListener tokenListener;
    private ValueEventListener queueListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue_progress);

        tokenId = getIntent().getStringExtra(Constants.EXTRA_TOKEN_ID);
        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        serviceId = getIntent().getStringExtra(Constants.EXTRA_SERVICE_ID);

        if (tokenId == null) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        loadTokenDetails();
        listenToQueueUpdates();
    }

    private void initViews() {
        tvTokenNumber = findViewById(R.id.tvTokenNumber);
        tvPeopleAhead = findViewById(R.id.tvPeopleAhead);
        tvEstWaitTime = findViewById(R.id.tvEstWaitTime);
        tvNowServing = findViewById(R.id.tvNowServing);
        tvCenterName = findViewById(R.id.tvCenterName);
        tvServiceName = findViewById(R.id.tvServiceName);
        tvBookedTime = findViewById(R.id.tvBookedTime);
        chipStatus = findViewById(R.id.chipStatus);
        ivStep1 = findViewById(R.id.ivStep1);
        ivStep2 = findViewById(R.id.ivStep2);
        ivStep3 = findViewById(R.id.ivStep3);
        ivStep4 = findViewById(R.id.ivStep4);
        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        btnCancelToken = findViewById(R.id.btnCancelToken);

        btnCancelToken.setOnClickListener(v -> showCancelDialog());
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadTokenDetails() {
        tokenListener = FirebaseHelper.getInstance().getTokensRef()
                .child(tokenId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        currentToken = snapshot.getValue(UserToken.class);
                        if (currentToken != null) {
                            currentToken.setTokenId(snapshot.getKey());
                            updateUI();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(QueueProgressActivity.this, 
                                R.string.error_generic, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void listenToQueueUpdates() {
        if (centerId == null || serviceId == null) return;

        queueListener = FirebaseHelper.getInstance().getTokensRef()
                .orderByChild("centerId")
                .equalTo(centerId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int peopleAhead = 0;
                        String nowServing = "-";

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            UserToken token = ds.getValue(UserToken.class);
                            if (token != null && serviceId.equals(token.getServiceId())) {
                                if (Constants.TOKEN_STATUS_SERVING.equals(token.getStatus())) {
                                    nowServing = token.getTokenNumber();
                                } else if (Constants.TOKEN_STATUS_WAITING.equals(token.getStatus())) {
                                    if (currentToken != null && 
                                            token.getTimestamp() < currentToken.getTimestamp()) {
                                        peopleAhead++;
                                    }
                                }
                            }
                        }

                        tvPeopleAhead.setText(String.valueOf(peopleAhead));
                        tvNowServing.setText(nowServing);
                        
                        // Estimate wait time (avg 5 min per person)
                        int estWait = peopleAhead * 5;
                        tvEstWaitTime.setText(String.valueOf(estWait));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Silent fail
                    }
                });
    }

    private void updateUI() {
        tvTokenNumber.setText(currentToken.getTokenNumber());
        tvCenterName.setText(currentToken.getCenterName());
        tvServiceName.setText(currentToken.getServiceName());
        tvBookedTime.setText(getString(R.string.booked_at, 
                DateTimeUtils.formatTime(currentToken.getTimestamp())));

        String status = currentToken.getStatus();
        updateStatusChip(status);
        updateProgressSteps(status);

        // Show/hide cancel button based on status
        boolean canCancel = Constants.TOKEN_STATUS_WAITING.equals(status);
        btnCancelToken.setVisibility(canCancel ? View.VISIBLE : View.GONE);
    }

    private void updateStatusChip(String status) {
        switch (status) {
            case Constants.TOKEN_STATUS_WAITING:
                chipStatus.setText(R.string.waiting);
                chipStatus.setChipBackgroundColorResource(R.color.waiting_orange);
                break;
            case Constants.TOKEN_STATUS_SERVING:
                chipStatus.setText(R.string.serving);
                chipStatus.setChipBackgroundColorResource(R.color.serving_green);
                break;
            case Constants.TOKEN_STATUS_SERVED:
                chipStatus.setText(R.string.served);
                chipStatus.setChipBackgroundColorResource(R.color.queue_blue);
                break;
            case Constants.TOKEN_STATUS_CANCELLED:
                chipStatus.setText(R.string.cancelled);
                chipStatus.setChipBackgroundColorResource(R.color.cancelled_red);
                break;
            case Constants.TOKEN_STATUS_NO_SHOW:
                chipStatus.setText(R.string.no_show);
                chipStatus.setChipBackgroundColorResource(R.color.cancelled_red);
                break;
            default:
                chipStatus.setText(status);
                chipStatus.setChipBackgroundColorResource(R.color.queue_blue);
        }
    }

    private void updateProgressSteps(String status) {
        int colorActive = getColor(R.color.queue_blue);
        int colorInactive = getColor(R.color.light_gray);

        // Reset all to inactive
        ivStep1.setColorFilter(colorActive); // Booked is always complete
        line1.setBackgroundColor(colorActive);
        ivStep2.setColorFilter(colorInactive);
        line2.setBackgroundColor(colorInactive);
        ivStep3.setColorFilter(colorInactive);
        line3.setBackgroundColor(colorInactive);
        ivStep4.setColorFilter(colorInactive);

        switch (status) {
            case Constants.TOKEN_STATUS_WAITING:
                ivStep2.setColorFilter(colorActive);
                break;
            case Constants.TOKEN_STATUS_SERVING:
                ivStep2.setColorFilter(colorActive);
                line2.setBackgroundColor(colorActive);
                ivStep3.setColorFilter(colorActive);
                break;
            case Constants.TOKEN_STATUS_SERVED:
                ivStep2.setColorFilter(colorActive);
                line2.setBackgroundColor(colorActive);
                ivStep3.setColorFilter(colorActive);
                line3.setBackgroundColor(colorActive);
                ivStep4.setColorFilter(colorActive);
                break;
        }
    }

    private void showCancelDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cancel_token)
                .setMessage(R.string.cancel_token_confirm)
                .setPositiveButton(R.string.yes, (dialog, which) -> cancelToken())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void cancelToken() {
        FirebaseHelper.getInstance().getTokensRef()
                .child(tokenId)
                .child("status")
                .setValue(Constants.TOKEN_STATUS_CANCELLED)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, R.string.token_cancelled, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> 
                        Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tokenListener != null) {
            FirebaseHelper.getInstance().getTokensRef().child(tokenId)
                    .removeEventListener(tokenListener);
        }
        if (queueListener != null && centerId != null) {
            FirebaseHelper.getInstance().getTokensRef()
                    .removeEventListener(queueListener);
        }
    }
}

