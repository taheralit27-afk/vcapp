package com.taher.vfcashlogger

data class Transaction(
    val id: Long,              // timestamp كمعرّف فريد
    val type: String,          // استلام / إرسال / سحب / شحن / دفع / غير معروف
    val senderName: String,    // اسم/رقم المرسل
    val amount: Double,        // المبلغ رقمياً
    val balance: String?,      // الرصيد بعد العملية
    val refNumber: String?,    // رقم العملية المرجعي
    val rawMessage: String,    // نص الرسالة الأصلي
    val timestamp: Long,       // وقت استلام الرسالة
    var commission: Double,    // العمولة المحسوبة (قابلة للتعديل)
    var isDelivered: Boolean = false,
    var deliveredAt: Long? = null
)
