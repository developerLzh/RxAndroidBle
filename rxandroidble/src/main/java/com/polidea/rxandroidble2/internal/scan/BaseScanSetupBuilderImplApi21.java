package com.polidea.rxandroidble2.internal.scan;

import com.polidea.rxandroidble2.internal.util.RxBleAdapterWrapper;

/**
 * Base class for API 21+ ScanSetupBuilder implementations.
 * Extracts the shared dependencies (adapter wrapper, result creator, settings emulator,
 * and scan objects converter) that are duplicated between Api21 and Api23 builders.
 */
abstract class BaseScanSetupBuilderImplApi21 implements ScanSetupBuilder {

    protected final RxBleAdapterWrapper rxBleAdapterWrapper;
    protected final InternalScanResultCreator internalScanResultCreator;
    protected final ScanSettingsEmulator scanSettingsEmulator;
    protected final AndroidScanObjectsConverter androidScanObjectsConverter;

    BaseScanSetupBuilderImplApi21(
            RxBleAdapterWrapper rxBleAdapterWrapper,
            InternalScanResultCreator internalScanResultCreator,
            ScanSettingsEmulator scanSettingsEmulator,
            AndroidScanObjectsConverter androidScanObjectsConverter
    ) {
        this.rxBleAdapterWrapper = rxBleAdapterWrapper;
        this.internalScanResultCreator = internalScanResultCreator;
        this.scanSettingsEmulator = scanSettingsEmulator;
        this.androidScanObjectsConverter = androidScanObjectsConverter;
    }
}
