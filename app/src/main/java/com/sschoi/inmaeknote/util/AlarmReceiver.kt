package com.sschoi.inmaeknote.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("event_name") ?: "경조사 알림"
        val type = intent.getStringExtra("event_type") ?: ""
        val message = "${title}님의 ${type} 일정이 있습니다."
        
        NotificationHelper.showNotification(context, title, message)
    }
}
