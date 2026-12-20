package com.example.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

fun str(lang: AppLanguage, ar: String, en: String): String = if (lang == AppLanguage.AR) ar else en

fun formatEgp(amount: Double, lang: AppLanguage): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    val formatted = formatter.format(amount)
    return if (lang == AppLanguage.AR) "$formatted ج.م" else "$formatted EGP"
}

fun formatTimeRemaining(endMillis: Long, nowMillis: Long, lang: AppLanguage): String {
    val diff = endMillis - nowMillis
    if (diff <= 0L) return str(lang, "منتهي", "Expired")
    val hours = (diff / (1000L * 60L * 60L)).toInt()
    val days = hours / 24
    return when {
        days >= 1 -> str(lang, "متبقي $days يوم", "$days days left")
        hours >= 1 -> str(lang, "متبقي $hours ساعة", "$hours hrs left")
        else -> {
            val mins = ((diff / (1000L * 60L)).toInt()).coerceAtLeast(1)
            str(lang, "متبقي $mins دقيقة", "$mins mins left")
        }
    }
}

fun formatCompactCount(count: Int): String {
    return when {
        count >= 1000 -> "${((count / 100.0).roundToInt() / 10.0)}K"
        else -> count.toString()
    }
}
