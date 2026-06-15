package com.polidea.rxandroidble2.internal.util;

import com.polidea.rxandroidble2.ClientComponent;

import bleshadow.javax.inject.Inject;
import bleshadow.javax.inject.Named;

public class LocationServicesStatusApi23 extends AbstractLocationServicesStatus {

    private final boolean isAndroidWear;
    private final int targetSdk;
    private final int deviceSdk;

    @Inject
    LocationServicesStatusApi23(
            CheckerLocationProvider checkerLocationProvider,
            CheckerScanPermission checkerScanPermission,
            @Named(ClientComponent.PlatformConstants.INT_TARGET_SDK) int targetSdk,
            @Named(ClientComponent.PlatformConstants.INT_DEVICE_SDK) int deviceSdk,
            @Named(ClientComponent.PlatformConstants.BOOL_IS_ANDROID_WEAR) boolean isAndroidWear
    ) {
        super(checkerLocationProvider, checkerScanPermission);
        this.targetSdk = targetSdk;
        this.deviceSdk = deviceSdk;
        this.isAndroidWear = isAndroidWear;
    }

    @Override
    protected boolean isLocationProviderEnabledRequired() {
        return !isAndroidWear && (
                // Apparently since device API 29 target SDK is not honored and location services need to be
                // turned on for the app to get scan results.
                // Based on issue https://github.com/Polidea/RxAndroidBle/issues/742
                deviceSdk >= 29 /* Build.VERSION_CODES.Q */
                        || targetSdk >= 23 /* Build.VERSION_CODES.M */
        );
    }
}
