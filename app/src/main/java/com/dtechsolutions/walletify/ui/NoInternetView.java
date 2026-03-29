package com.dtechsolutions.walletify.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dtechsolutions.walletify.R;

public class NoInternetView extends FrameLayout {

    public NoInternetView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public NoInternetView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public NoInternetView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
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
        LayoutInflater.from(context).inflate(R.layout.layout_no_internet_view, this, true);
    }
}
