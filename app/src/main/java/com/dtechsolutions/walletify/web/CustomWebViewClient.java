package com.dtechsolutions.walletify.web;

import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class CustomWebViewClient extends WebViewClient {
    private static final String ALLOWED_DOMAIN = "wallet.dilansriyantha.site";

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        Uri uri = request.getUrl();
        String host = uri.getHost();

        return host == null || !host.equals(ALLOWED_DOMAIN);
    }
}
