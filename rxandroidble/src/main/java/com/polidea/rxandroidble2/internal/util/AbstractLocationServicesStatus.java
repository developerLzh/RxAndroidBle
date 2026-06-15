package com.polidea.rxandroidble2.internal.util;

/**
 * Base class for API 23+ LocationServicesStatus implementations.
 * Extracts the shared logic for permission checking and location provider verification,
 * delegating the {@link #isLocationProviderEnabledRequired()} decision to subclasses.
 *
 * @see <a href="https://code.google.com/p/android/issues/detail?id=189090">Google Groups Discussion</a>
 */
public abstract class AbstractLocationServicesStatus implements LocationServicesStatus {

    private final CheckerLocationProvider checkerLocationProvider;
    private final CheckerScanPermission checkerScanPermission;

    protected AbstractLocationServicesStatus(
            CheckerLocationProvider checkerLocationProvider,
            CheckerScanPermission checkerScanPermission
    ) {
        this.checkerLocationProvider = checkerLocationProvider;
        this.checkerScanPermission = checkerScanPermission;
    }

    @Override
    public boolean isLocationPermissionOk() {
        return checkerScanPermission.isScanRuntimePermissionGranted();
    }

    @Override
    public boolean isLocationProviderOk() {
        return !isLocationProviderEnabledRequired() || checkerLocationProvider.isLocationProviderEnabled();
    }

    /**
     * A function that returns true if the location services may be needed to be turned ON.
     * Since there are no official guidelines for Android Wear, check is typically disabled for Wear.
     *
     * @return true if Location Services need to be turned ON
     */
    protected abstract boolean isLocationProviderEnabledRequired();
}
