package com.taher.vfcashlogger

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.regex.Pattern

/**
 * يعتمد فقط على نمطين دقيقين مستخرجين من الرسائل الحقيقية لـ VF-Cash:
 *
 * ── تحويل ──────────────────────────────────────────────────
 * تم تحويل 195 جنيه لرقم 01023941553 مصاريف الخدمة 1 جنيه
 * رصيد حسابك فى فودافون كاش الحالي 90.19.
 * تاريخ العملية 14:30 26-07-13 :
 * رقم العملية 021679532590 :
 *
 * ── استلام ─────────────────────────────────────────────────
 * تم استلام مبلغ 179.00 جنيه من 01017646564؛
 * المسجل بإسم فاطمه لبيب فريد عراقى الطويل
 * على رقم محفظتك 01039709963 بتاريخ 15:09 26-07-13.
 * رصيدك الحالي: 269.19 جنيه
 * رقم العملية: 021680501333
 */
object TransactionParser {

    // نمط التحويل — يلتقط: المبلغ، رقم المستلم، الرصيد، الوقت، التاريخ، رقم العملية
    private val TRANSFER_P = Pattern.compile(
        "تم تحويل\\s+([\\d.]+)\\s+جنيه\\s+لرقم\\s+(\\d+)" +
        ".*?" +
        "رصيد حسابك\\s+(?:فى|في)\\s+فودافون كاش\\s+الحالي\\s+([\\d.]+)" +
        ".*?" +
        "تاريخ العملية\\s+(\\d{1,2}:\\d{2})\\s+(\\d{2}-\\d{2}-\\d{2})" +
        ".*?" +
        "رقم العملية\\s+(\\d+)",
        Pattern.DOTALL
    )

    // نمط الاستلام — يلتقط: المبلغ، رقم المرسل، اسم المرسل، الوقت، التاريخ، الرصيد، رقم العملية
    private val RECEIVE_P = Pattern.compile(
        "تم استلام مبلغ\\s+([\\d.]+)\\s+جنيه\\s+من\\s+(\\d+)[؛;]?" +
        "\\s*المسجل بإسم\\s+(.+?)\\s+على رقم محفظتك\\s+\\d+" +
        "\\s+بتاريخ\\s+(\\d{1,2}:\\d{2})\\s+(\\d{2}-\\d{2}-\\d{2})" +
        ".*?" +
        "رصيدك الحالي:\\s*([\\d.]+)\\s+جنيه" +
        ".*?" +
        "رقم العملية:\\s*(\\d+)",
        Pattern.DOTALL
    )

    // قائمة المرسلين المعتمدين من ڤودافون كاش
    private val KNOWN_SENDERS = listOf("vf-cash", "vf cash", "vfcash", "vodafone", "ڤودافون", "فودافون")

    /**
     * يقبل الرسالة فقط إذا كانت من مرسل معتمد
     * وتطابق أحد النمطين الدقيقين (تحويل أو استلام).
     * يرفض كل رسائل ڤودافون الأخرى (عروض، تنبيهات، إلخ).
     */
    fun isVodafoneCashMessage(sender: String, body: String): Boolean {
        val sl = sender.trim().lowercase()
        if (KNOWN_SENDERS.none { sl == it || sl.contains(it) }) return false
        return TRANSFER_P.matcher(body).find() || RECEIVE_P.matcher(body).find()
    }

    fun parse(sender: String, body: String, timestamp: Long): Transaction? {

        // ── محاولة تحويل ──────────────────────────────────
        val tm = TRANSFER_P.matcher(body)
        if (tm.find()) {
            val amount    = tm.group(1)?.toDoubleOrNull() ?: return null
            val recipient = tm.group(2) ?: ""
            val balance   = tm.group(3)
            val time      = tm.group(4) ?: ""
            val date      = tm.group(5) ?: ""
            val ref       = tm.group(6)
            val ts        = parseTs(date, time) ?: timestamp
            return Transaction(
                id          = ts,
                type        = "إرسال",
                senderName  = recipient,
                amount      = amount,
                balance     = balance,
                refNumber   = ref,
                rawMessage  = body,
                timestamp   = ts,
                commission  = CommissionCalculator.calculate("إرسال", amount)
            )
        }

        // ── محاولة استلام ─────────────────────────────────
        val rm = RECEIVE_P.matcher(body)
        if (rm.find()) {
            val amount      = rm.group(1)?.toDoubleOrNull() ?: return null
            val senderPhone = rm.group(2) ?: ""
            val senderName  = rm.group(3)?.trim() ?: ""
            val time        = rm.group(4) ?: ""
            val date        = rm.group(5) ?: ""
            val balance     = rm.group(6)
            val ref         = rm.group(7)
            val ts          = parseTs(date, time) ?: timestamp
            val displayName = if (senderName.isNotBlank()) "$senderPhone ($senderName)" else senderPhone
            return Transaction(
                id          = ts,
                type        = "استلام",
                senderName  = displayName,
                amount      = amount,
                balance     = balance,
                refNumber   = ref,
                rawMessage  = body,
                timestamp   = ts,
                commission  = CommissionCalculator.calculate("استلام", amount)
            )
        }

        return null
    }

    /**
     * يحوّل التاريخ والوقت المستخرجين من الرسالة إلى timestamp.
     * الصيغة: "14:30" + "26-07-13" → yy-MM-dd HH:mm
     */
    private fun parseTs(date: String, time: String): Long? = try {
        SimpleDateFormat("yy-MM-dd HH:mm", Locale.getDefault()).parse("$date $time")?.time
    } catch (e: Exception) { null }
}
