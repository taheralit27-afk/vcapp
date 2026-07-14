package com.taher.vfcashlogger
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
object TransactionStore {
    private const val PREFS_NAME = "vfcash_prefs"
    private const val KEY_TX     = "transactions_json"
    fun getAll(context: Context): List<Transaction> {
        val arr = JSONArray(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_TX, "[]") ?: "[]")
        return (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
    }
    fun getPending(context: Context)  = getAll(context).filter { !it.isDelivered }
    fun getDelivered(context: Context)= getAll(context).filter {  it.isDelivered }
    fun saveTransaction(context: Context, tx: Transaction) {
        val list = getAll(context).toMutableList()
        if (list.none { it.id == tx.id }) { list.add(0, tx); saveAll(context, list) }
    }
    fun markDelivered(context: Context, id: Long) {
        val list = getAll(context).toMutableList()
        val i = list.indexOfFirst { it.id == id }
        if (i >= 0) { list[i] = list[i].copy(isDelivered = true, deliveredAt = System.currentTimeMillis()); saveAll(context, list) }
    }
    fun updateCommission(context: Context, id: Long, commission: Double) {
        val list = getAll(context).toMutableList()
        val i = list.indexOfFirst { it.id == id }
        if (i >= 0) { list[i] = list[i].copy(commission = commission); saveAll(context, list) }
    }
    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_TX, "[]").apply()
    }
    private fun saveAll(context: Context, list: List<Transaction>) {
        val arr = JSONArray(); list.forEach { arr.put(toJson(it)) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_TX, arr.toString()).apply()
    }
    private fun toJson(tx: Transaction) = JSONObject().apply {
        put("id", tx.id); put("type", tx.type); put("senderName", tx.senderName)
        put("amount", tx.amount); put("balance", tx.balance); put("refNumber", tx.refNumber)
        put("rawMessage", tx.rawMessage); put("timestamp", tx.timestamp)
        put("commission", tx.commission); put("isDelivered", tx.isDelivered); put("deliveredAt", tx.deliveredAt)
    }
    private fun fromJson(o: JSONObject) = Transaction(
        id = o.getLong("id"), type = o.getString("type"), senderName = o.optString("senderName","غير معروف"),
        amount = o.getDouble("amount"), balance = o.optString("balance", null),
        refNumber = o.optString("refNumber", null), rawMessage = o.getString("rawMessage"),
        timestamp = o.getLong("timestamp"), commission = o.optDouble("commission", 0.0),
        isDelivered = o.optBoolean("isDelivered", false),
        deliveredAt = o.optLong("deliveredAt").takeIf { it != 0L }
    )
}
