package com.dtechsolutions.walletify.interfaces;

public interface PageLoadCallback {
    void onStartLoading();
    void onFinishedLoading();
    void onError(String message);
}
