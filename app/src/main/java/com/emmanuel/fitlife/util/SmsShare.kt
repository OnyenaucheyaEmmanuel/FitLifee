package com.emmanuel.fitlife.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

fun Context.launchSms(body: String, phone: String? = null) {
    val uri = Uri.parse("smsto:" + (phone ?: ""))
    val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
        putExtra("sms_body", body)
    }
    startActivity(intent)
}

@Composable
fun rememberSmsLauncher(): (String, String?) -> Unit {
    val ctx = LocalContext.current
    return { body, phone ->
        ctx.launchSms(body, phone)
    }
}
