package com.queueless.app.ui.admin;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.queueless.app.R;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

public class CancelTokenActivity extends AppCompatActivity {

    private TextInputLayout tilTokenNumber, tilReason;
    private TextInputEditText etTokenNumber, etReason;
    private TextView tvWarning;
    private MaterialButton btnConfirm, btnCancel;

    private FirebaseHelper firebaseHelper;
    private String centerId;
    private String serviceId;
    private int tokenNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cancel_token);

        firebaseHelper = FirebaseHelper.getInstance();

        // Get data from intent
        centerId = getIntent().getStringExtra(Constants.EXTRA_CENTER_ID);
        serviceId = getIntent().getStringExtra(Constants.EXTRA_SERVICE_ID);
        tokenNumber = getIntent().getIntExtra(Constants.EXTRA_TOKEN_NUMBER, 0);

        initViews();
        setupToolbar();
        setupListeners();
    }

    private void initViews() {
        tilTokenNumber = findViewById(R.id.tilTokenNumber);
        tilReason = findViewById(R.id.tilReason);
        etTokenNumber = findViewById(R.id.etTokenNumber);
        etReason = findViewById(R.id.etReason);
        tvWarning = findViewById(R.id.tvWarning);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnCancel = findViewById(R.id.btnCancel);

        if (tokenNumber > 0) {
            etTokenNumber.setText(String.valueOf(tokenNumber));
        }
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.cancel_token);
        }
    }

    private void setupListeners() {
        btnConfirm.setOnClickListener(v -> cancelToken());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void cancelToken() {
        String tokenStr = etTokenNumber.getText() != null ? etTokenNumber.getText().toString().trim() : "";
        String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";

        if (tokenStr.isEmpty()) {
            tilTokenNumber.setError(getString(R.string.required_field));
            return;
        }

        int token;
        try {
            token = Integer.parseInt(tokenStr);
        } catch (NumberFormatException e) {
            tilTokenNumber.setError(getString(R.string.error_invalid_number));
            return;
        }

        btnConfirm.setEnabled(false);

        // Update token status in database
        firebaseHelper.getTokensRef().orderByChild("tokenNumber").equalTo(token)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (com.google.firebase.database.DataSnapshot tokenSnapshot : snapshot.getChildren()) {
                                tokenSnapshot.getRef().child("status").setValue(Constants.TOKEN_STATUS_CANCELLED);
                                if (!reason.isEmpty()) {
                                    tokenSnapshot.getRef().child("cancelReason").setValue(reason);
                                }
                            }
                            Toast.makeText(CancelTokenActivity.this, R.string.token_cancelled, Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            btnConfirm.setEnabled(true);
                            Toast.makeText(CancelTokenActivity.this, R.string.token_not_found, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        btnConfirm.setEnabled(true);
                        Toast.makeText(CancelTokenActivity.this, R.string.error_cancelling_token, Toast.LENGTH_SHORT).show();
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
