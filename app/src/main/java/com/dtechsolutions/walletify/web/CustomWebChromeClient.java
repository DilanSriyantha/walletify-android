package com.dtechsolutions.walletify.web;

import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.ProgressBar;

public class CustomWebChromeClient extends WebChromeClient {

    private final ProgressBar progressBar;

    public CustomWebChromeClient(ProgressBar progressBar) {
        this.progressBar = progressBar;
    }

    @Override
    public void onProgressChanged(WebView view, int newProgress) {
        progressBar.setProgress(newProgress);

        if(newProgress == 100)
            progressBar.setVisibility(ProgressBar.GONE);
        else
            progressBar.setVisibility(ProgressBar.VISIBLE);
    }
}
