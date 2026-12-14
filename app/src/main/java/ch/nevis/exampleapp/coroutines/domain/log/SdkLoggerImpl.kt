/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.domain.log

import java.lang.ref.WeakReference
import java.util.Date

/**
 * Default implementation of [SdkLogger] interface. It is the owner of the SDK event log: it stores the logged messages
 * in an [ArrayList] object and notifies the receivers with an immutable copy of the whole log each time a new message
 * is logged.
 *
 * @constructor Creates a new instance.
 */
class SdkLoggerImpl : SdkLogger {

    //region Properties
    /**
     * The lock that guards the properties below, as a message may be logged on any thread. The receivers are notified
     * while this lock is held, so they always receive the copies of the log in the order of the changes.
     */
    private val lock = Any()

    /**
     * The SDK event log. A simple [ArrayList] that contains the log items in the order they were logged. This mutable
     * list never leaves this class, the receivers always get a copy of it.
     */
    private val logItems = ArrayList<LogItem>()

    /**
     * A list of receivers those should be notified about the changes of the log.
     */
    private val logReceivers = ArrayList<WeakReference<SdkLogReceiver>>()
    //endregion

    //region SdkLogger
    override fun addLogReceiver(logReceiver: SdkLogReceiver) {
        synchronized(lock) {
            logReceivers.add(WeakReference(logReceiver))

            // The new receiver gets a copy of the current log immediately. As it happens while the lock is held, it
            // cannot miss a message that is logged on another thread at the same time.
            logReceiver.logItemsChanged(logItems.toList())
        }
    }

    override fun removeLogReceiver(logReceiver: SdkLogReceiver) {
        synchronized(lock) {
            logReceivers.removeAll { logReceiverWeakReference ->
                // The references of the already garbage collected receivers are removed as well.
                val receiver = logReceiverWeakReference.get()
                receiver == null || receiver === logReceiver
            }
        }
    }

    override fun log(message: String) {
        synchronized(lock) {
            logItems.add(LogItem(Date(), message))
            if (logReceivers.isEmpty()) {
                // There is nobody to notify, no copy is needed.
                return
            }

            // The receivers get an immutable copy of the log, as they may use it on other threads and after the next
            // message is logged. The same copy is shared by all the receivers.
            val logItemsCopy = logItems.toList()
            logReceivers.forEach {
                it.get()?.logItemsChanged(logItemsCopy)
            }
        }
    }
    //endregion
}
