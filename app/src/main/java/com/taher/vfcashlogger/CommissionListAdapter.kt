package com.taher.vfcashlogger

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommissionListAdapter(
    private val context: Context,
    private val items: List<Transaction>
) : RecyclerView.Adapter<CommissionListAdapter.VH>() {

    private val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvLine:   TextView = v.findViewById(R.id.tvCommLine)
        val tvStatus: TextView = v.findViewById(R.id.tvCommStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(context).inflate(R.layout.item_commission, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val tx = items[pos]
        h.tvLine.text   = "${tx.type} | ${tx.amount} جنيه | عمولة: ${tx.commission.toInt()} جنيه | ${fmt.format(Date(tx.timestamp))}"
        h.tvStatus.text = if (tx.isDelivered) "✔ تم التسليم" else "⏳ معلقة"
        h.tvStatus.setTextColor(
            if (tx.isDelivered)
                context.resources.getColor(android.R.color.holo_green_dark, null)
            else
                context.resources.getColor(android.R.color.holo_orange_dark, null)
        )
    }
}
