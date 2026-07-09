package com.taher.vfcashlogger

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Telephony
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PendingFragment : Fragment() {

    private lateinit var adapter: TransactionAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view    = inflater.inflate(R.layout.fragment_pending, container, false)
        val rv      = view.findViewById<RecyclerView>(R.id.rvPending)
        tvEmpty     = view.findViewById(R.id.tvEmpty)

        adapter     = TransactionAdapter(
            requireContext(),
            TransactionStore.getPending(requireContext()).toMutableList(),
            showDeliverButton = true,
            onDeliver = { refresh() }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter        = adapter

        view.findViewById<Button>(R.id.btnScan).setOnClickListener { scanOldSms() }
        refresh()
        return view
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val list = TransactionStore.getPending(requireContext())
        adapter.updateList(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun scanOldSms() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_SMS)
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "محتاج إذن قراءة الرسائل", Toast.LENGTH_SHORT).show()
            return
        }
        var found = 0
        val cursor = requireContext().contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            null, null, "${Telephony.Sms.DATE} DESC"
        )
        cursor?.use {
            val aIdx = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bIdx = it.getColumnIndex(Telephony.Sms.BODY)
            val dIdx = it.getColumnIndex(Telephony.Sms.DATE)
            while (it.moveToNext()) {
                val sender = it.getString(aIdx) ?: ""; val body = it.getString(bIdx) ?: ""
                val ts     = it.getLong(dIdx)
                if (TransactionParser.isVodafoneCashMessage(sender, body)) {
                    TransactionParser.parse(sender, body, ts)?.let { tx ->
                        TransactionStore.saveTransaction(requireContext(), tx); found++
                    }
                }
            }
        }
        Toast.makeText(requireContext(), "تم العثور على $found معاملة", Toast.LENGTH_LONG).show()
        refresh()
    }
}
