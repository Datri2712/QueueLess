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

public class MarkTokenServedActivity extends AppCompatActivity {

    private TextInputLayout tilTokenNumber;
    private TextInputEditText etTokenNumber;
    private TextView tvCurrentServing;
    private MaterialButton btnConfirm;

    private FirebaseHelper firebaseHelper;
    private String centerId;
    private String serviceId;
    private int tokenNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_token_served);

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
        etTokenNumber = findViewById(R.id.etTokenNumber);
        tvCurrentServing = findViewById(R.id.tvCurrentServing);
        btnConfirm = findViewById(R.id.btnConfirm);

        if (tokenNumber > 0) {
            etTokenNumber.setText(String.valueOf(tokenNumber));
            tvCurrentServing.setText(getString(R.string.token_number_format, tokenNumber));
        }
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.mark_served);
        }
    }

    private void setupListeners() {
        btnConfirm.setOnClickListener(v -> markServed());
    }

    private void markServed() {
        String tokenStr = etTokenNumber.getText() != null ? etTokenNumber.getText().toString().trim() : "";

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
                                tokenSnapshot.getRef().child("status").setValue(Constants.TOKEN_STATUS_COMPLETED);
                            }
                            Toast.makeText(MarkTokenServedActivity.this, R.string.token_marked_served, Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            btnConfirm.setEnabled(true);
                            Toast.makeText(MarkTokenServedActivity.this, R.string.token_not_found, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        btnConfirm.setEnabled(true);
                        Toast.makeText(MarkTokenServedActivity.this, R.string.error_marking_served, Toast.LENGTH_SHORT).show();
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
