package com.polidea.rxandroidble2.sample.util;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.polidea.rxandroidble2.RxBleConnection;
import com.polidea.rxandroidble2.RxBleDevice;
import com.polidea.rxandroidble2.sample.DeviceActivity;
import com.polidea.rxandroidble2.sample.SampleApplication;

import io.reactivex.disposables.Disposable;

/**
 * Base class for sample activities that manage a BLE connection.
 * Extracts the commonly duplicated connection state checking, disconnect handling,
 * and device initialization logic.
 */
public abstract class BaseConnectionActivity extends AppCompatActivity {

    protected RxBleDevice bleDevice;
    private Disposable stateDisposable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String macAddress = getIntent().getStringExtra(DeviceActivity.EXTRA_MAC_ADDRESS);
        bleDevice = SampleApplication.getRxBleClient(this).getBleDevice(macAddress);
    }

    protected boolean isConnected() {
        return bleDevice.getConnectionState() == RxBleConnection.RxBleConnectionState.CONNECTED;
    }

    protected void triggerDisconnect(Disposable connectionDisposable) {
        if (connectionDisposable != null) {
            connectionDisposable.dispose();
        }
    }

    protected void observeConnectionState(ConnectionStateListener listener) {
        stateDisposable = bleDevice.observeConnectionStateChanges()
                .observeOn(io.reactivex.android.schedulers.AndroidSchedulers.mainThread())
                .subscribe(listener::onConnectionStateChanged);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (stateDisposable != null) {
            stateDisposable.dispose();
        }
    }

    protected String getMacAddress() {
        return getIntent().getStringExtra(DeviceActivity.EXTRA_MAC_ADDRESS);
    }

    public interface ConnectionStateListener {
        void onConnectionStateChanged(RxBleConnection.RxBleConnectionState newState);
    }
}
