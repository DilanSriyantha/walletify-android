package com.dtechsolutions.walletify.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dtechsolutions.walletify.R;

public class LoadingView extends FrameLayout {

    private LinearLayout loadingIndicator;

    public LoadingView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public LoadingView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public LoadingView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public void show() {
        setVisibility(VISIBLE);
    }

    public void hide() {
        setVisibility(GONE);
    }

    public boolean isVisible() {
        return getVisibility() == VISIBLE;
    }

    private void init(Context context) {
        LayoutInflater.from(context)
                .inflate(R.layout.layout_layout_view, this, true);

        initializeViews();
        setupLoadingIndicatorAnimation(context);
    }

    private void initializeViews() {
        loadingIndicator = findViewById(R.id.loading_indicator);
    }

    private void setupLoadingIndicatorAnimation(Context context) {
        Animation anim = AnimationUtils.loadAnimation(context, R.anim.fade_breathing);
        loadingIndicator.setAnimation(anim);
    }
}
