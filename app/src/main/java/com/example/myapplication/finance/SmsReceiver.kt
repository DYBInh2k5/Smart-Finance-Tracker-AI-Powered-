package com.example.myapplication.finance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.example.myapplication.finance.data.AppDatabase
import com.example.myapplication.finance.data.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            val db = context?.let { AppDatabase.getDatabase(it) } ?: return
            
            for (message in messages) {
                val sender = message.displayOriginatingAddress ?: "Unknown"
                val body = message.displayMessageBody ?: ""
                
                Log.d("SmsReceiver", "From: $sender, Message: $body")
                
                if (isBankSms(sender, body)) {
                    val amount = parseAmount(body)
                    if (amount != 0.0) {
                        scope.launch {
                            db.transactionDao().insert(
                                Transaction(
                                    sender = sender,
                                    body = body,
                                    amount = amount,
                                    category = detectCategory(body)
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun isBankSms(sender: String, body: String): Boolean {
        val bankKeywords = listOf("VCB", "Techcombank", "TPBank", "Agribank", "VietinBank", "MBBank")
        return bankKeywords.any { sender.contains(it, ignoreCase = true) || body.contains(it, ignoreCase = true) }
    }

    private fun parseAmount(body: String): Double {
        // Cải tiến Regex để bắt số tiền sau các từ khóa như "GD +", "tang", "giam"
        val regex = Regex("""([+-]?\d{1,3}([,.]\d{3})*)""")
        val match = regex.find(body)
        var amount = match?.value?.replace(",", "")?.replace(".", "")?.toDoubleOrNull() ?: 0.0
        
        // Xác định chi ra hay thu vào dựa trên nội dung (tạm thời)
        if (body.contains("GD -", ignoreCase = true) || body.contains("thanh toan", ignoreCase = true)) {
            if (amount > 0) amount = -amount
        }
        return amount
    }

    private fun detectCategory(body: String): String {
        return when {
            body.contains("Grab", true) || body.contains("Be", true) -> "Di chuyển"
            body.contains("Shopee", true) || body.contains("Lazada", true) -> "Mua sắm"
            body.contains("An", true) || body.contains("Phu", true) -> "Ăn uống"
            else -> "Khác"
        }
    }
}
