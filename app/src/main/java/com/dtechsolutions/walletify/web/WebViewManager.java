package com.dtechsolutions.walletify.web;

import android.graphics.Bitmap;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import com.dtechsolutions.walletify.interfaces.PageLoadCallback;

import java.util.ArrayList;
import java.util.List;

public class WebViewManager {

    private final WebView webView;
    private final List<PageLoadCallback> pageLoadListeners;

    public WebViewManager(WebView webView) {
        this.webView = webView;
        this.pageLoadListeners = new ArrayList<>();
    }

    public void configure(ProgressBar progressBar) {
        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);

        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        settings.setLoadsImagesAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebViewClient(new CustomWebViewClient());
        webView.setWebChromeClient(
                new CustomWebChromeClient(progressBar)
        );
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pageLoadListeners.forEach(PageLoadCallback::onFinishedLoading);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                pageLoadListeners.forEach(PageLoadCallback::onStartLoading);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if(request.isForMainFrame()) {
                    pageLoadListeners.forEach(l -> l.onError(error.getDescription().toString()));
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                if(request.isForMainFrame()) {
                    pageLoadListeners.forEach(l -> l.onError("HTTP Error: " + errorResponse.getStatusCode()));
                }
            }
        });
    }

    public void addPageLoadListener(PageLoadCallback listener) {
        this.pageLoadListeners.add(listener);
    }

    public void removePageLoadListener(PageLoadCallback listener) {
        this.pageLoadListeners.remove(listener);
    }

    public void load(String url) {
        webView.loadUrl(url);
    }

    public boolean canGoBack() {
        return webView.canGoBack();
    }

    public void goBack() {
        webView.goBack();
    }

}
