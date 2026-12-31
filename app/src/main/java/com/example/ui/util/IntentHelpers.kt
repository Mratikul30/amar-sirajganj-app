package com.example.ui.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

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

const val APP_DOWNLOAD_URL = "https://github.com/Mratikul30/amar-sirajganj-app/releases/latest"

const val SHARE_FOOTER_BN =
    "\n\n— আমার সিরাজগঞ্জ অ্যাপ থেকে শেয়ার করা হয়েছে\n📲 অ্যাপ ডাউনলোড করুন: $APP_DOWNLOAD_URL"

private fun buildFinalShareText(rawText: String): String {
    val clean = rawText.trim()
    if (clean.isBlank()) return "📲 অ্যাপ ডাউনলোড করুন: $APP_DOWNLOAD_URL"
    return if (clean.contains(APP_DOWNLOAD_URL)) {
        clean
    } else {
        "$clean$SHARE_FOOTER_BN"
    }
}

fun shareText(context: Context, text: String, chooserTitle: String = "শেয়ার করুন") {
    val finalText = buildFinalShareText(text)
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

suspend fun sharePostWithImage(
    context: Context,
    text: String,
    imageUrl: String?,
    chooserTitle: String = "শেয়ার করুন"
) {
    val finalText = buildFinalShareText(text)
    val cleanUrl = imageUrl?.trim()?.takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    }

    if (cleanUrl == null) {
        withContext(Dispatchers.Main) { shareText(context, finalText, chooserTitle) }
        return
    }

    val downloadedFile = withContext(Dispatchers.IO) {
        downloadImageToCache(context, cleanUrl)
    }

    withContext(Dispatchers.Main) {
        if (downloadedFile == null || !downloadedFile.exists() || downloadedFile.length() == 0L) {
            shareText(context, finalText, chooserTitle)
            return@withContext
        }
        try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                downloadedFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, finalText)
                clipData = ClipData.newRawUri("shared_post_image", contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            shareText(context, finalText, chooserTitle)
        }
    }
}

private fun downloadImageToCache(context: Context, imageUrl: String): File? {
    var connection: HttpURLConnection? = null
    return try {
        val shareDir = File(context.cacheDir, "shared_images")
        if (!shareDir.exists()) {
            shareDir.mkdirs()
        }
        // Clean up older temporary shared images
        val cutoff = System.currentTimeMillis() - 60 * 60 * 1000L
        shareDir.listFiles()?.forEach { old ->
            if (old.lastModified() < cutoff) old.delete()
        }

        val url = URL(imageUrl)
        connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 10000
            instanceFollowRedirects = true
            doInput = true
        }
        connection.connect()
        if (connection.responseCode !in 200..299) return null

        val contentType = connection.contentType?.lowercase().orEmpty()
        val ext = when {
            contentType.contains("png") -> "png"
            contentType.contains("webp") -> "webp"
            else -> "jpg"
        }
        val outFile = File(shareDir, "share_${System.currentTimeMillis()}.$ext")
        connection.inputStream.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        outFile
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}
