package com.example.project

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast

object SOSHelper {
    fun sendSOS(context: Context, phoneNumber: String, message: String) {
        if (phoneNumber.isBlank()) {
            Toast.makeText(context, "Please set SOS contact in Settings", Toast.LENGTH_LONG).show()
            return
        }

        try {
            val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            Toast.makeText(context, "SOS Message Sent to $phoneNumber", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to send SMS: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}