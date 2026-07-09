package com.taher.vfcashlogger

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter(
    private val context: Context,
    private var items: MutableList<Transaction>,
    private val showDeliverButton: Boolean = true,
    private val onDeliver: ((Transaction) -> Unit)? = null
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFmt = SimpleDateFormat("HH:mm",      Locale.getDefault())

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvType:       TextView  = v.findViewById(R.id.tvType)
        val tvSender:     TextView  = v.findViewById(R.id.tvSender)
        val tvAmount:     TextView  = v.findViewById(R.id.tvAmount)
        val tvDate:       TextView  = v.findViewById(R.id.tvDate)
        val tvTime:       TextView  = v.findViewById(R.id.tvTime)
        val tvBalance:    TextView  = v.findViewById(R.id.tvBalance)
        val tvRef:        TextView  = v.findViewById(R.id.tvRef)
        val etCommission: EditText  = v.findViewById(R.id.etCommission)
        val btnDeliver:   Button    = v.findViewById(R.id.btnDeliver)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val tx = items[position]
        val ts = Date(tx.timestamp)

        h.tvType.text    = tx.type
        h.tvSender.text  = "المرسل: ${tx.senderName}"
        h.tvAmount.text  = "المبلغ: ${tx.amount} جنيه"
        h.tvDate.text    = "التاريخ: ${dateFmt.format(ts)}"
        h.tvTime.text    = "الوقت: ${timeFmt.format(ts)}"
        h.tvBalance.text = "الرصيد: ${tx.balance ?: "-"}"
        h.tvRef.text     = if (tx.refNumber != null) "رقم العملية: ${tx.refNumber}" else ""
        h.tvRef.visibility = if (tx.refNumber != null) View.VISIBLE else View.GONE

        // تعيين العمولة بدون إطلاق listener
        h.etCommission.removeTextChangedListener(h.etCommission.tag as? TextWatcher)
        h.etCommission.setText(tx.commission.toInt().toString())

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val v = s.toString().toDoubleOrNull() ?: return
                if (v != tx.commission) {
                    TransactionStore.updateCommission(context, tx.id, v)
                    items[h.adapterPosition] = items[h.adapterPosition].copy(commission = v)
                }
            }
        }
        h.etCommission.tag = watcher
        h.etCommission.addTextChangedListener(watcher)

        h.btnDeliver.visibility = if (showDeliverButton) View.VISIBLE else View.GONE
        h.btnDeliver.setOnClickListener {
            TransactionStore.markDelivered(context, tx.id)
            items.removeAt(h.adapterPosition)
            notifyItemRemoved(h.adapterPosition)
            onDeliver?.invoke(tx)
        }
    }

    fun updateList(newList: List<Transaction>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
