package com.taher.vfcashlogger
data class Transaction(
    val id: Long, val type: String, val senderName: String,
    val amount: Double, val balance: String?, val refNumber: String?,
    val rawMessage: String, val timestamp: Long,
    var commission: Double, var isDelivered: Boolean = false, var deliveredAt: Long? = null
)
