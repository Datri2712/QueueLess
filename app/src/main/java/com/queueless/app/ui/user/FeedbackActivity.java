package com.queueless.app.ui.user;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.queueless.app.R;
import com.queueless.app.model.Feedback;
import com.queueless.app.utils.FirebaseHelper;

public class FeedbackActivity extends AppCompatActivity {

    private TextInputEditText etFeedback;
    private RatingBar ratingBar;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.feedback);
        }

        firebaseHelper = FirebaseHelper.getInstance();
        initViews();
    }

    private void initViews() {
        etFeedback = findViewById(R.id.etFeedback);
        ratingBar = findViewById(R.id.ratingBar);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        btnSubmit.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        String feedbackText = etFeedback.getText() != null ? etFeedback.getText().toString().trim() : "";
        float rating = ratingBar.getRating();

        if (TextUtils.isEmpty(feedbackText)) {
            etFeedback.setError(getString(R.string.error_feedback_required));
            etFeedback.requestFocus();
            return;
        }

        if (rating == 0) {
            Toast.makeText(this, R.string.error_rating_required, Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) {
            Toast.makeText(this, R.string.error_not_logged_in, Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        String feedbackId = firebaseHelper.getFeedbackRef().push().getKey();
        Feedback feedback = new Feedback(
                feedbackId,
                uid,
                feedbackText,
                rating,
                System.currentTimeMillis()
        );

        firebaseHelper.getFeedbackRef().child(feedbackId).setValue(feedback)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.thank_you_feedback, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSubmit.setEnabled(true);
                    Toast.makeText(this, R.string.error_submit_failed, Toast.LENGTH_SHORT).show();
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
