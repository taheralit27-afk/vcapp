package com.taher.vfcashlogger

import java.util.regex.Pattern

object TransactionParser {

    private val typeKeywords = linkedMapOf(
        "استلام"    to listOf("استلمت", "تم استلام", "تم إيداع", "تم ايداع"),
        "إرسال"    to listOf("تم إرسال", "تم ارسال", "تم تحويل"),
        "سحب"      to listOf("تم سحب", "سحب نقدي"),
        "شحن"      to listOf("تم شحن", "إعادة شحن", "شحن محفظت"),
        "دفع/سداد" to listOf("تم دفع", "تم سداد", "سداد")
    )

    private val amountPattern  = Pattern.compile("(?:بمبلغ|مبلغ|قيمتها|قيمته)?\\s*([\\d,]+\\.?\\d*)\\s*(?:جنيه|EGP|ج\\.م)")
    private val balancePattern = Pattern.compile("(?:رصيدك(?:\\s*الحالي|\\s*الجديد)?|الرصيد(?:\\s*الحالي|\\s*المتاح)?)\\s*[:\\-]?\\s*([\\d,]+\\.?\\d*)\\s*(?:جنيه|EGP|ج\\.م)?")
    private val refPattern     = Pattern.compile("(?:رقم العملية|رقم المرجع|Ref(?:erence)?(?:\\s*No\\.?)?|كود العملية)\\s*[:\\-]?\\s*([A-Za-z0-9]+)")
    private val phonePattern   = Pattern.compile("\\b(01[0125][0-9]{8})\\b")

    fun isVodafoneCashMessage(sender: String, body: String): Boolean {
        val senderLower = sender.lowercase()
        val knownSenders = listOf("vodafone", "vfcash", "vf cash", "ڤودافون", "فودافون")
        val containsKnownSender = knownSenders.any { senderLower.contains(it) }
        val containsCashKeyword = body.contains("كاش") || body.contains("محفظت") || body.contains("Vodafone Cash")
        val hasAmount = amountPattern.matcher(body).find()
        return (containsKnownSender || containsCashKeyword) && hasAmount
    }

    fun parse(sender: String, body: String, timestamp: Long): Transaction? {
        val amountMatcher = amountPattern.matcher(body)
        if (!amountMatcher.find()) return null

        val amountStr = amountMatcher.group(1)?.replace(",", "") ?: return null
        val amount = amountStr.toDoubleOrNull() ?: return null

        var type = "غير معروف"
        for ((label, keywords) in typeKeywords) {
            if (keywords.any { body.contains(it) }) {
                type = label; break
            }
        }

        val balance     = balancePattern.matcher(body).let { if (it.find()) it.group(1) else null }
        val ref         = refPattern.matcher(body).let    { if (it.find()) it.group(1) else null }
        val phone       = phonePattern.matcher(body).let  { if (it.find()) it.group(1) else null }
        val senderName  = phone ?: sender.ifBlank { "ڤودافون كاش" }
        val commission  = CommissionCalculator.calculate(type, amount)

        return Transaction(
            id          = timestamp,
            type        = type,
            senderName  = senderName,
            amount      = amount,
            balance     = balance,
            refNumber   = ref,
            rawMessage  = body,
            timestamp   = timestamp,
            commission  = commission
        )
    }
}
