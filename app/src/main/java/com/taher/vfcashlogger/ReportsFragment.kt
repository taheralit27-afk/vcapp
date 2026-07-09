package com.taher.vfcashlogger

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.Calendar

class ReportsFragment : Fragment() {

    private lateinit var tvTitle:    TextView
    private lateinit var tvCount:    TextView
    private lateinit var tvAmtIn:    TextView
    private lateinit var tvAmtOut:   TextView
    private lateinit var tvComm:     TextView
    private lateinit var tvDelivered:TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_reports, container, false)
        tvTitle     = view.findViewById(R.id.tvReportTitle)
        tvCount     = view.findViewById(R.id.tvReportCount)
        tvAmtIn     = view.findViewById(R.id.tvReportAmtIn)
        tvAmtOut    = view.findViewById(R.id.tvReportAmtOut)
        tvComm      = view.findViewById(R.id.tvReportComm)
        tvDelivered = view.findViewById(R.id.tvReportDelivered)

        view.findViewById<Button>(R.id.btnWeek).setOnClickListener    { showReport("أسبوع",       daysAgo(7))   }
        view.findViewById<Button>(R.id.btnMonth).setOnClickListener   { showReport("شهر",         daysAgo(30))  }
        view.findViewById<Button>(R.id.btnQuarter).setOnClickListener { showReport("ربع سنة",     daysAgo(90))  }
        view.findViewById<Button>(R.id.btnYear).setOnClickListener    { showReport("سنة",         daysAgo(365)) }

        showReport("أسبوع", daysAgo(7))
        return view
    }

    private fun showReport(label: String, fromTs: Long) {
        val all   = TransactionStore.getAll(requireContext()).filter { it.timestamp >= fromTs }
        val inTx  = all.filter { it.type.contains("استلام") || it.type.contains("إيداع") }
        val outTx = all.filter { it.type.contains("إرسال") || it.type.contains("تحويل") }

        tvTitle.text     = "تقرير آخر $label"
        tvCount.text     = "عدد المعاملات: ${all.size}"
        tvAmtIn.text     = "إجمالي المستلم: %.2f جنيه (${inTx.size} عملية)".format(inTx.sumOf { it.amount })
        tvAmtOut.text    = "إجمالي المرسل:  %.2f جنيه (${outTx.size} عملية)".format(outTx.sumOf { it.amount })
        tvComm.text      = "إجمالي العمولات: %.0f جنيه".format(all.sumOf { it.commission })
        tvDelivered.text = "تم تسليمها: ${all.count { it.isDelivered }} | معلقة: ${all.count { !it.isDelivered }}"
    }

    private fun daysAgo(days: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return cal.timeInMillis
    }
}
