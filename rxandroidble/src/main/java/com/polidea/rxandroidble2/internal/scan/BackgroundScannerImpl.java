package com.polidea.rxandroidble2.internal.scan;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.bluetooth.le.BluetoothLeScanner;
import android.content.Intent;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.polidea.rxandroidble2.exceptions.BleScanException;
import com.polidea.rxandroidble2.internal.RxBleLog;
import com.polidea.rxandroidble2.internal.util.RxBleAdapterWrapper;
import com.polidea.rxandroidble2.scan.BackgroundScanner;
import com.polidea.rxandroidble2.scan.ScanFilter;
import com.polidea.rxandroidble2.scan.ScanResult;
import com.polidea.rxandroidble2.scan.ScanSettings;

import java.util.ArrayList;
import java.util.List;

import bleshadow.javax.inject.Inject;

@TargetApi(26 /* Build.VERSION_CODES.O */)
public class BackgroundScannerImpl implements BackgroundScanner {

    private static final int NO_ERROR = 0;
    private final RxBleAdapterWrapper rxBleAdapterWrapper;
    private final AndroidScanObjectsConverter scanObjectsConverter;
    private final InternalScanResultCreator internalScanResultCreator;
    private final InternalToExternalScanResultConverter internalToExternalScanResultConverter;

    @Inject
    BackgroundScannerImpl(RxBleAdapterWrapper rxBleAdapterWrapper,
                          AndroidScanObjectsConverter scanObjectsConverter,
                          InternalScanResultCreator internalScanResultCreator,
                          InternalToExternalScanResultConverter internalToExternalScanResultConverter) {
        this.rxBleAdapterWrapper = rxBleAdapterWrapper;
        this.scanObjectsConverter = scanObjectsConverter;
        this.internalScanResultCreator = internalScanResultCreator;
        this.internalToExternalScanResultConverter = internalToExternalScanResultConverter;
    }

    @RequiresApi(26 /* Build.VERSION_CODES.O */)
    @Override
    public void scanBleDeviceInBackground(@NonNull PendingIntent callbackIntent, ScanSettings scanSettings, ScanFilter... scanFilters) {
        if (Build.VERSION.SDK_INT < 26 /* Build.VERSION_CODES.O */) {
            RxBleLog.w("PendingIntent based scanning is available for Android O and higher only.");
            throw new BleScanException(BleScanException.SCAN_FAILED_FEATURE_UNSUPPORTED);
        }
        if (!rxBleAdapterWrapper.isBluetoothEnabled()) {
            RxBleLog.w("PendingIntent based scanning is available only when Bluetooth is ON.");
            throw new BleScanException(BleScanException.BLUETOOTH_DISABLED);
        }

        RxBleLog.i("Requesting pending intent based scan.");
        final List<android.bluetooth.le.ScanFilter> nativeScanFilters = scanObjectsConverter.toNativeFilters(scanFilters);
        final android.bluetooth.le.ScanSettings nativeScanSettings = scanObjectsConverter.toNativeSettings(scanSettings);
        final int scanStartResult = rxBleAdapterWrapper.startLeScan(nativeScanFilters, nativeScanSettings, callbackIntent);

        if (scanStartResult != NO_ERROR) {
            final BleScanException bleScanException = new BleScanException(scanStartResult);
            RxBleLog.w(bleScanException, "Failed to start scan"); // TODO?
            throw bleScanException;
        }
    }

    @RequiresApi(26 /* Build.VERSION_CODES.O */)
    @Override
    public void stopBackgroundBleScan(@NonNull PendingIntent callbackIntent) {
        if (Build.VERSION.SDK_INT < 26 /* Build.VERSION_CODES.O */) {
            RxBleLog.w("PendingIntent based scanning is available for Android O and higher only.");
            throw new IllegalStateException("PendingIntent based scanning requires Android O (API 26) or higher");
        }
        if (!rxBleAdapterWrapper.isBluetoothEnabled()) {
            RxBleLog.w("Cannot stop background scan — Bluetooth is disabled. The scan may have already been stopped by the system.");
            return;
        }

        RxBleLog.i("Stopping pending intent based scan.");
        rxBleAdapterWrapper.stopLeScan(callbackIntent);
    }

    @Override
    public List<ScanResult> onScanResultReceived(@NonNull Intent intent) {
        final int callbackType = intent.getIntExtra(BluetoothLeScanner.EXTRA_CALLBACK_TYPE, -1);
        final int errorCode = intent.getIntExtra(BluetoothLeScanner.EXTRA_ERROR_CODE, NO_ERROR);

        if (errorCode != NO_ERROR) {
            throw new BleScanException(errorCode);
        }

        final List<android.bluetooth.le.ScanResult> nativeScanResults = extractScanResults(intent);
        ArrayList<ScanResult> scanResults = new ArrayList<>();

        if (nativeScanResults != null) {
            for (android.bluetooth.le.ScanResult result : nativeScanResults) {
                scanResults.add(convertScanResultToRxAndroidBLEModel(callbackType, result));
            }
        }

        return scanResults;
    }

    @SuppressWarnings("unchecked")
    private static List<android.bluetooth.le.ScanResult> extractScanResults(@NonNull Intent intent) {
        return (List<android.bluetooth.le.ScanResult>) intent.getSerializableExtra(BluetoothLeScanner.EXTRA_LIST_SCAN_RESULT);
    }

    private ScanResult convertScanResultToRxAndroidBLEModel(int callbackType, android.bluetooth.le.ScanResult result) {
        return internalToExternalScanResultConverter.apply(internalScanResultCreator.create(callbackType, result));
    }
}
