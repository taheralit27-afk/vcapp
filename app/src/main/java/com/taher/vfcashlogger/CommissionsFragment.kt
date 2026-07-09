package com.taher.vfcashlogger

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CommissionsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_commissions, container, false)
        refresh(view)
        return view
    }

    override fun onResume() { super.onResume(); view?.let { refresh(it) } }

    private fun refresh(view: View) {
        val all        = TransactionStore.getAll(requireContext())
        val pending    = all.filter { !it.isDelivered }
        val delivered  = all.filter {  it.isDelivered }

        val totalComm  = all.sumOf { it.commission }
        val pendingComm= pending.sumOf { it.commission }
        val delivComm  = delivered.sumOf { it.commission }

        view.findViewById<TextView>(R.id.tvTotalComm).text       = "إجمالي العمولات: %.0f جنيه".format(totalComm)
        view.findViewById<TextView>(R.id.tvPendingComm).text     = "عمولات معلقة: %.0f جنيه".format(pendingComm)
        view.findViewById<TextView>(R.id.tvDeliveredComm).text   = "عمولات محصّلة: %.0f جنيه".format(delivComm)

        val rv = view.findViewById<RecyclerView>(R.id.rvCommissions)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = CommissionListAdapter(requireContext(), all)
    }
}
