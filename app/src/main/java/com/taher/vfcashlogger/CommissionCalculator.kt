package com.taher.vfcashlogger

import kotlin.math.ceil

/**
 * حاسبة العمولات حسب القواعد التالية:
 *
 * استلام:
 *   < 500       → 5 جنيه ثابت
 *   500 - 999   → 10 جنيه ثابت
 *   ≥ 1000      → 15 جنيه × عدد الآلاف (ceiling)
 *
 * إرسال/تحويل:
 *   < 1000      → 5 جنيه ثابت
 *   ≥ 1000      → 10 جنيه × عدد الآلاف (ceiling)
 *
 * باقي الأنواع (سحب، شحن، دفع) → 0
 */
object CommissionCalculator {

    fun calculate(type: String, amount: Double): Double {
        return when {
            isReceiving(type) -> calcReceiving(amount)
            isSending(type)   -> calcSending(amount)
            else              -> 0.0
        }
    }

    private fun isReceiving(type: String) =
        type.contains("استلام") || type.contains("إيداع") || type.contains("ايداع")

    private fun isSending(type: String) =
        type.contains("إرسال") || type.contains("ارسال") || type.contains("تحويل")

    private fun calcReceiving(amount: Double): Double = when {
        amount < 500  -> 5.0
        amount < 1000 -> 10.0
        else          -> ceil(amount / 1000.0) * 15.0
    }

    private fun calcSending(amount: Double): Double = when {
        amount < 1000 -> 5.0
        else          -> ceil(amount / 1000.0) * 10.0
    }
}
