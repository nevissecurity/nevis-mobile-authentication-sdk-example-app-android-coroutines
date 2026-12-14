/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.domain.log

/**
 * An interface declaration of an SDK event logger. Implement this interface to be able to log SDK events
 * and to be able to notify receivers about the changes of the SDK event log.
 *
 * The implementation of this interface is the owner, the single source of truth of the SDK event log. The receivers
 * get the whole log each time it changes, they do not have to collect the log items.
 */
interface SdkLogger {

    /**
     * Adds a new receiver object to this logger. The receiver is notified immediately with the current SDK event log, then
     * each time a new message is logged.
     *
     * @param logReceiver The log receiver instance.
     */
    fun addLogReceiver(logReceiver: SdkLogReceiver)

    /**
     * Removes a receiver object from this logger. The removed receiver will not be notified anymore about new messages.
     *
     * @param logReceiver The log receiver instance.
     */
    fun removeLogReceiver(logReceiver: SdkLogReceiver)

    /**
     * Logs a new message. Can be called from any thread.
     *
     * @param message The message to be logged.
     */
    fun log(message: String)
}
