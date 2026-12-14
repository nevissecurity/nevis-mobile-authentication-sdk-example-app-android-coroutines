/*
 * Nevis Mobile Authentication SDK Example App
 *
 * Copyright © 2022-2026. Nevis Security AG. All rights reserved.
 */

package ch.nevis.exampleapp.coroutines.ui.main

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ch.nevis.exampleapp.coroutines.R
import ch.nevis.exampleapp.coroutines.domain.log.LogItem
import java.text.SimpleDateFormat

/**
 * An implementation of [ListAdapter] abstract class that renders [LogItem] objects into recycler items.
 *
 * This adapter does not store the log items. The whole, updated log has to be passed to [submitList] each time
 * the log changes, and the adapter calculates the difference between the previous and the new list on a background
 * thread and updates only the changed items.
 *
 * @constructor Creates a new instance.
 * @param context An Android [Context] object for resolving resources and to obtain a [LayoutInflater]
 *  instance.
 */
class LogRecyclerViewAdapter(private val context: Context) :
    ListAdapter<LogItem, LogRecyclerViewAdapter.LogViewHolder>(LogItemDiffCallback) {

    //region Properties
    /**
     * A [LayoutInflater] object for inflating view holders.
     */
    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    /**
     * A [SimpleDateFormat] instance that is used for formatting timestamp of log items.
     */
    @SuppressLint("SimpleDateFormat")
    private val dateFormatter = SimpleDateFormat(context.getString(R.string.log_item_date_format))
    //endregion

    //region ListAdapter

    /** @suppress */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder =
        LogViewHolder(layoutInflater.inflate(R.layout.item_log, parent, false))

    /** @suppress */
    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.messageTextView.text = null

        getItem(position).let { logItem: LogItem ->
            holder.logItem = logItem
            holder.messageTextView.text = context.getString(R.string.log_item, dateFormatter.format(logItem.date), logItem.message)
        }
    }
    //endregion

    //region LogItemDiffCallback

    /**
     * The [DiffUtil.ItemCallback] implementation that is used to calculate the difference between two lists of
     * [LogItem] objects.
     */
    private object LogItemDiffCallback : DiffUtil.ItemCallback<LogItem>() {

        /**
         * A [LogItem] object has no identifier, the references are compared. It is correct as long as a logged
         * message is represented by the same [LogItem] instance in each list that is submitted to the adapter.
         */
        override fun areItemsTheSame(oldItem: LogItem, newItem: LogItem): Boolean = oldItem === newItem

        override fun areContentsTheSame(oldItem: LogItem, newItem: LogItem): Boolean = oldItem == newItem
    }
    //endregion

    //region AuthenticatorViewHolder

    /**
     * A [RecyclerView.ViewHolder] implementation that represents a log item. It holds only a [TextView] the log message will be set into.
     *
     * @constructor Creates a new instance.
     * @param itemView The item view provided by recycler view.
     */
    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        //region Properties
        /**
         * A [TextView] the log message will be set into.
         */
        val messageTextView: TextView = itemView.findViewById(R.id.messageTextView)

        /**
         * The [LogItem] object that is rendered into the message text view.
         */
        var logItem: LogItem? = null
        //endregion
    }
    //endregion
}
