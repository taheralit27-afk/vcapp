package com.taher.vfcashlogger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        for (msg in Telephony.Sms.Intents.getMessagesFromIntent(intent)) {
            val sender    = msg.originatingAddress ?: ""
            val body      = msg.messageBody ?: ""
            val timestamp = msg.timestampMillis
            if (TransactionParser.isVodafoneCashMessage(sender, body)) {
                TransactionParser.parse(sender, body, timestamp)
                    ?.let { TransactionStore.saveTransaction(context, it) }
            }
        }
    }
}
