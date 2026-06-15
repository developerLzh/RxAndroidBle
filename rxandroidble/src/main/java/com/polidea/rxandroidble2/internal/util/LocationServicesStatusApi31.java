package com.polidea.rxandroidble2.internal.util;

import android.annotation.TargetApi;

import com.polidea.rxandroidble2.ClientComponent;

import bleshadow.javax.inject.Inject;
import bleshadow.javax.inject.Named;

@TargetApi(31 /* Build.VERSION_CODES.S */)
public class LocationServicesStatusApi31 extends AbstractLocationServicesStatus {

    private final boolean isAndroidWear;
    private final boolean isNearbyPermissionNeverForLoc;

    @Inject
    LocationServicesStatusApi31(
            CheckerLocationProvider checkerLocationProvider,
            CheckerScanPermission checkerScanPermission,
            @Named(ClientComponent.PlatformConstants.BOOL_IS_ANDROID_WEAR) boolean isAndroidWear,
            @Named(ClientComponent.PlatformConstants.BOOL_IS_NEARBY_PERMISSION_NEVER_FOR_LOCATION) boolean isNearbyPermissionNeverForLoc
    ) {
        super(checkerLocationProvider, checkerScanPermission);
        this.isAndroidWear = isAndroidWear;
        this.isNearbyPermissionNeverForLoc = isNearbyPermissionNeverForLoc;
    }

    @Override
    protected boolean isLocationProviderEnabledRequired() {
        if (isAndroidWear) {
            return false;
        }
        return !isNearbyPermissionNeverForLoc;
    }
}
