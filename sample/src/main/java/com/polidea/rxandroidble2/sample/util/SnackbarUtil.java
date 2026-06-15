package com.polidea.rxandroidble2.sample.util;

import android.app.Activity;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;

/**
 * Shared utility for displaying Snackbar messages across sample activities.
 */
public class SnackbarUtil {

    private SnackbarUtil() {
        // Utility class
    }

    public static void showShort(Activity activity, int rootViewId, String message) {
        final View rootView = activity.findViewById(rootViewId);
        if (rootView != null) {
            Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show();
        }
    }

    public static void showShort(Activity activity, int rootViewId, int messageResId) {
        final View rootView = activity.findViewById(rootViewId);
        if (rootView != null) {
            Snackbar.make(rootView, messageResId, Snackbar.LENGTH_SHORT).show();
        }
    }

    public static void showConnectionError(Activity activity, int rootViewId, Throwable throwable) {
        showShort(activity, rootViewId, "Connection error: " + throwable);
    }
}
