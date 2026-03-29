package com.dtechsolutions.walletify.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.dtechsolutions.walletify.R;
import com.dtechsolutions.walletify.interfaces.PageLoadCallback;
import com.dtechsolutions.walletify.utils.NetworkUtils;
import com.dtechsolutions.walletify.web.WebViewManager;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "[MainActivity]";
    private static final String BASE_URL = "https://wallet.dilansriyantha.site";
    private static final int MAX_RETRY_COUNT = 5;

    private boolean isRefreshing = false;
    private boolean isRetrying = false;

    private int retryCount = 0;

    private SwipeRefreshLayout swipeRefreshLayout;

    private WebView webView;
    private ProgressBar progressBar;

    private WebViewManager webViewManager;

    private LoadingView loadingView;
    private NoInternetView noInternetView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        initializeWebView();
        setupBackNavigation();
        setupPullToRefresh();
        setupLoadingScreenListener();
        loadInitialPage();
    }

    private void initializeViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);

        loadingView = findViewById(R.id.loading_view);
        noInternetView = findViewById(R.id.no_internet_screen);
    }

    private void initializeWebView() {
        webViewManager = new WebViewManager(webView);
        webViewManager.configure(progressBar);
    }

    private void setupLoadingScreenListener() {
        webViewManager.addPageLoadListener(new PageLoadCallback() {
            @Override
            public void onStartLoading() {
                startRefreshing();
                Log.i(TAG, "Page has started loading.");
            }

            @Override
            public void onFinishedLoading() {
                stopLoading();
                stopRefreshing();
                Log.i(TAG, "Page has finished loading.");
            }

            @Override
            public void onError(String message) {
                Log.d(TAG, "PageLoadError: " + message);
                handleRetry();
            }
        });
    }

    private void loadInitialPage() {
        if(NetworkUtils.isNetworkAvailable(this)) {
            hideOfflineState();
            showWebView();
            webViewManager.load(BASE_URL);
        }else{
            showOfflineState();
        }
    }

    private void showWebView() {
        webView.setVisibility(View.VISIBLE);
    }

    private void showOfflineState() {
        if(loadingView.isVisible()) loadingView.hide();
        noInternetView.show();
        webView.setVisibility(View.GONE);

        Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
    }

    private void hideOfflineState() {
        if(noInternetView.isVisible()) noInternetView.hide();
        webView.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Connected to the internet.", Toast.LENGTH_SHORT).show();
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if(webView.canGoBack()){
                            webView.goBack();
                        }else{
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                });
    }

    private void setupPullToRefresh() {
        swipeRefreshLayout.setColorSchemeResources(R.color.primary);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            if(NetworkUtils.isNetworkAvailable(this)) {
                startRefreshing();
                startLoading();
                webView.reload();
            }else {
                isRefreshing = true;
                handleRetry();
            }

            webView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) ->
                swipeRefreshLayout.setEnabled(scrollY == 0)
            );
        });
    }

    private void handleRetry() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            stopRefreshing();
            hideOfflineState();
            loadInitialPage();
            return;
        }

        if(retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            isRetrying = true;

            long delay = (long) Math.pow(2, retryCount) * 1000;

            webView.postDelayed(() -> {
                Log.i(TAG, "retry " + retryCount + ", isRetrying: " + isRetrying + ", isRefreshing: " + isRefreshing);
                webView.reload();
                handleRetry();
            }, delay);
        }else{
            Log.i(TAG, "Failed to load, try again later.");

            stopRefreshing();
            isRetrying = false;
            retryCount = 0;

            Toast.makeText(this, "Failed to load, try again later.", Toast.LENGTH_SHORT).show();
        }
    }

    private void startLoading() {
        loadingView.show();
    }

    private void stopLoading() {
        loadingView.hide();
    }

    private void startRefreshing() {
        if(isRefreshing) return;

        swipeRefreshLayout.setRefreshing(true);
        isRefreshing = true;
    }

    private void stopRefreshing() {
        if(!isRefreshing) return;

        swipeRefreshLayout.setRefreshing(false);
        isRefreshing = false;
    }

    @Override
    protected void onPause() {
        webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if(webView != null){
            webView.destroy();
        }
        super.onDestroy();
    }
}