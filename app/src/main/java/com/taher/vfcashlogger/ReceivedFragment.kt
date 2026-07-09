package com.taher.vfcashlogger

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ReceivedFragment : Fragment() {

    private lateinit var adapter: TransactionAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_received, container, false)
        val rv   = view.findViewById<RecyclerView>(R.id.rvReceived)
        tvEmpty  = view.findViewById(R.id.tvEmptyReceived)

        adapter  = TransactionAdapter(
            requireContext(),
            TransactionStore.getDelivered(requireContext()).toMutableList(),
            showDeliverButton = false
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter        = adapter
        refresh()
        return view
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val list = TransactionStore.getDelivered(requireContext())
        adapter.updateList(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }
}
