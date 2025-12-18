package com.queueless.app.ui.user;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.queueless.app.R;
import com.queueless.app.utils.Constants;

public class TokenConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_token_confirmation);

        int tokenNumber = getIntent().getIntExtra(Constants.EXTRA_TOKEN_NUMBER, 0);
        String centerName = getIntent().getStringExtra(Constants.EXTRA_CENTER_NAME);
        String serviceName = getIntent().getStringExtra(Constants.EXTRA_SERVICE_NAME);
        String tokenId = getIntent().getStringExtra(Constants.EXTRA_TOKEN_ID);

        TextView tvTokenNumber = findViewById(R.id.tvTokenNumber);
        TextView tvCenterName = findViewById(R.id.tvCenterName);
        TextView tvServiceName = findViewById(R.id.tvServiceName);
        TextView tvSuccessMessage = findViewById(R.id.tvSuccessMessage);
        MaterialButton btnViewQueue = findViewById(R.id.btnViewQueue);
        MaterialButton btnHome = findViewById(R.id.btnHome);

        tvTokenNumber.setText(String.format("#%03d", tokenNumber));
        if (centerName != null) tvCenterName.setText(centerName);
        if (serviceName != null) tvServiceName.setText(serviceName);
        tvSuccessMessage.setText(R.string.token_booked_success);

        btnViewQueue.setOnClickListener(v -> {
            Intent intent = new Intent(TokenConfirmationActivity.this, LiveQueueStatusActivity.class);
            intent.putExtra(Constants.EXTRA_TOKEN_ID, tokenId);
            intent.putExtra(Constants.EXTRA_TOKEN_NUMBER, tokenNumber);
            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(TokenConfirmationActivity.this, UserDashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, UserDashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
