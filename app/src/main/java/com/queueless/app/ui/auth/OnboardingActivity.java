package com.queueless.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.queueless.app.R;
import com.queueless.app.adapter.OnboardingAdapter;
import com.queueless.app.utils.PrefsManager;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsLayout;
    private MaterialButton btnNext;
    private TextView tvSkip;
    private OnboardingAdapter adapter;
    private int[] layouts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        PrefsManager prefs = PrefsManager.getInstance(this);
        if (!prefs.isFirstLaunch()) {
            launchLogin();
            return;
        }
        
        setContentView(R.layout.activity_onboarding);
        
        viewPager = findViewById(R.id.viewPager);
        dotsLayout = findViewById(R.id.dotsLayout);
        btnNext = findViewById(R.id.btnNext);
        tvSkip = findViewById(R.id.tvSkip);
        
        layouts = new int[]{
                R.layout.onboarding_slide1,
                R.layout.onboarding_slide2,
                R.layout.onboarding_slide3
        };
        
        adapter = new OnboardingAdapter(layouts);
        viewPager.setAdapter(adapter);
        
        addDots(0);
        
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                addDots(position);
                if (position == layouts.length - 1) {
                    btnNext.setText(R.string.get_started);
                } else {
                    btnNext.setText(R.string.next);
                }
            }
        });
        
        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < layouts.length - 1) {
                viewPager.setCurrentItem(current + 1);
            } else {
                prefs.setFirstLaunch(false);
                launchLogin();
            }
        });
        
        tvSkip.setOnClickListener(v -> {
            prefs.setFirstLaunch(false);
            launchLogin();
        });
    }
    
    private void addDots(int currentPage) {
        dotsLayout.removeAllViews();
        ImageView[] dots = new ImageView[layouts.length];
        
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new ImageView(this);
            int size = (int) (8 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(4, 0, 4, 0);
            dots[i].setLayoutParams(params);
            
            if (i == currentPage) {
                dots[i].setBackgroundResource(R.drawable.dot_active);
            } else {
                dots[i].setBackgroundResource(R.drawable.dot_inactive);
            }
            dotsLayout.addView(dots[i]);
        }
    }
    
    private void launchLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

