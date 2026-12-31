package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun dialPhoneNumber(context: Context, rawPhone: String) {
    val sanitized = rawPhone.replace(Regex("[^0-9+]"), "")
    if (sanitized.isBlank()) {
        Toast.makeText(context, "বৈধ ফোন নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "ফোন ডায়ালার খোলা যায়নি", Toast.LENGTH_SHORT).show()
    }
}

fun openExternalUrl(context: Context, url: String) {
    val trimmed = url.trim()
    if (trimmed.isBlank()) return
    val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else if (!trimmed.contains("://") && !trimmed.contains(":")) {
        "https://$trimmed"
    } else {
        Toast.makeText(context, "অবৈধ লিংক", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val uri = Uri.parse(normalized)
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            Toast.makeText(context, "অবৈধ লিংক", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "লিংক খোলা যায়নি", Toast.LENGTH_SHORT).show()
    }
}

fun formatBangladeshWhatsAppNumber(rawNumber: String): String {
    val digitsOnly = rawNumber.replace(Regex("[^0-9]"), "")
    if (digitsOnly.isBlank()) return ""
    return when {
        digitsOnly.startsWith("880") -> digitsOnly
        digitsOnly.startsWith("88") && digitsOnly.length >= 12 -> digitsOnly
        digitsOnly.startsWith("0") -> "88$digitsOnly"
        else -> "88$digitsOnly"
    }
}

fun openWhatsApp(context: Context, whatsappNumber: String?, fallbackPhone: String) {
    val source = whatsappNumber?.trim()?.takeIf {
        it.isNotBlank() && !it.equals("null", ignoreCase = true)
    } ?: fallbackPhone
    val formatted = formatBangladeshWhatsAppNumber(source)
    if (formatted.isBlank()) {
        Toast.makeText(context, "বৈধ হোয়াটসঅ্যাপ নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
        return
    }
    openExternalUrl(context, "https://wa.me/$formatted")
}

const val SHARE_FOOTER_BN = "\n— আমার সিরাজগঞ্জ অ্যাপ থেকে শেয়ার করা হয়েছে"

fun shareText(context: Context, text: String, chooserTitle: String = "শেয়ার করুন") {
    val clean = text.trim()
    if (clean.isBlank()) return
    val finalText = if (clean.contains("আমার সিরাজগঞ্জ অ্যাপ থেকে শেয়ার")) {
        clean
    } else {
        "$clean$SHARE_FOOTER_BN"
    }
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, finalText)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    } catch (_: Exception) {
        Toast.makeText(context, "শেয়ার করা যায়নি", Toast.LENGTH_SHORT).show()
    }
}

