/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.ui.main

import androidx.lifecycle.ViewModel
import ch.nevis.exampleapp.coroutines.domain.log.LogItem
import ch.nevis.exampleapp.coroutines.domain.log.SdkLogReceiver
import ch.nevis.exampleapp.coroutines.domain.log.SdkLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * View model implementation of Main activity.
 *
 * The SDK event log is owned by the [SdkLogger], this view model does not collect the log items. It only publishes
 * the snapshot of the log it receives from the [SdkLogger] as a [StateFlow], so the view can collect it.
 *
 * @constructor Creates a new instance.
 * @param sdkLogger An injected instance of an implementation of [SdkLogger] interface.
 */
@HiltViewModel
class MainActivityViewModel @Inject constructor(private val sdkLogger: SdkLogger) :
    ViewModel(),
    SdkLogReceiver {

    //region Properties
    /**
     * Private, mutable backing property of the public [StateFlow] property.
     */
    private val _logItems = MutableStateFlow<List<LogItem>>(emptyList())

    /**
     * The [StateFlow] that holds the SDK event log, that is the list of all [LogItem] objects in the order they were
     * logged. A new, immutable list is emitted when new messages are logged. A [StateFlow] keeps only the latest value,
     * so a collector that is not active (e.g.: the application is in the background) receives the latest list when it
     * starts collecting again, which contains the messages logged in the meantime as well.
     */
    val logItems: StateFlow<List<LogItem>> = _logItems.asStateFlow()
    //endregion

    //region Initialization
    init {
        // At initialization time we add this view model to the [SdkLogger] as a log receiver. It must be done
        // after the initialization of the properties above, as the current log is received during this call.
        sdkLogger.addLogReceiver(this)
    }
    //endregion

    //region ViewModel
    override fun onCleared() {
        super.onCleared()

        // Removing this view model from log receivers of the [SdkLogger].
        sdkLogger.removeLogReceiver(this)
    }
    //endregion

    //region SdkLogReceiver
    override fun logItemsChanged(logItems: List<LogItem>) {
        // This method may be called on any thread, setting the value of a [MutableStateFlow] is thread-safe and does
        // not suspend. If more messages are logged before a collector receives the value, only the latest list is
        // delivered to it. Nothing is lost this way, as each list contains the whole log.
        _logItems.value = logItems
    }
    //endregion
}
