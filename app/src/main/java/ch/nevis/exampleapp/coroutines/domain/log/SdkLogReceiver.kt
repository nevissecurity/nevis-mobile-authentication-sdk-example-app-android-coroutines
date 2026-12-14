/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.domain.log

/**
 * An interface declaration of an SDK log receiver. Implement this interface and add an instance of the implementation to a [SdkLogger]
 * instance to be able to receive the SDK event log each time it changes.
 */
interface SdkLogReceiver {

    /**
     * Triggered with the current SDK event log right after this receiver is added to a [SdkLogger], and each time a new log
     * item/message is logged after that.
     *
     * The received list is an immutable snapshot of the whole log: it never changes, a new list is received with the next change.
     * A [LogItem] object that is part of multiple snapshots is always the same instance.
     *
     * **IMPORTANT:** This method is called on the thread that logged the message while the [SdkLogger] is locked, this is how
     * it is guaranteed the snapshots are received in the order of the changes. The implementation must return quickly and must
     * not log an SDK event.
     *
     * @param logItems The whole SDK event log, all the log items in the order they were logged.
     */
    fun logItemsChanged(logItems: List<LogItem>)
}
