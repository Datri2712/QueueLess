package com.queueless.app.ui.user;

import android.content.Intent;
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
import com.queueless.app.adapter.TokenAdapter;
import com.queueless.app.model.UserToken;
import com.queueless.app.utils.Constants;
import com.queueless.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyTokensActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TokenAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseHelper firebaseHelper;
    private List<UserToken> tokenList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tokens);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.my_tokens);
        }

        firebaseHelper = FirebaseHelper.getInstance();
        tokenList = new ArrayList<>();

        initViews();
        loadTokens();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TokenAdapter(tokenList, token -> {
            Intent intent = new Intent(MyTokensActivity.this, LiveQueueStatusActivity.class);
            intent.putExtra(Constants.EXTRA_TOKEN_ID, token.getTokenId());
            intent.putExtra(Constants.EXTRA_CENTER_ID, token.getCenterId());
            intent.putExtra(Constants.EXTRA_SERVICE_ID, token.getServiceId());
            intent.putExtra(Constants.EXTRA_TOKEN_NUMBER, token.getTokenNumber());
            intent.putExtra(Constants.EXTRA_CENTER_NAME, token.getCenterName());
            intent.putExtra(Constants.EXTRA_SERVICE_NAME, token.getServiceName());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadTokens() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);
        
        firebaseHelper.getUserTokensRef().child(uid)
                .orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        tokenList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            UserToken token = data.getValue(UserToken.class);
                            if (token != null) {
                                tokenList.add(token);
                            }
                        }
                        // Sort by timestamp descending (newest first)
                        Collections.sort(tokenList, (t1, t2) -> 
                                Long.compare(t2.getTimestamp(), t1.getTimestamp()));
                        
                        adapter.notifyDataSetChanged();
                        progressBar.setVisibility(View.GONE);
                        
                        if (tokenList.isEmpty()) {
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
                        tvEmptyState.setText(R.string.error_loading_tokens);
                        tvEmptyState.setVisibility(View.VISIBLE);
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
