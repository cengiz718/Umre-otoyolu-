package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val trLocale = Locale.forLanguageTag("tr-TR")

    fun formatTry(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(trLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "${nf.format(amount)} ₺"
    }

    fun formatUsd(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(trLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "$${nf.format(amount)}"
    }

    fun formatSar(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(trLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "${nf.format(amount)} SAR"
    }

    fun formatKm(km: Int): String {
        val nf = NumberFormat.getNumberInstance(trLocale)
        return "${nf.format(km)} km"
    }

    fun formatDateTime(millis: Long): String {
        if (millis <= 0L) return "Henüz kaydedilmedi"
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", trLocale)
        return sdf.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, HH:mm", trLocale)
        return sdf.format(Date(millis))
    }

    fun shareToWhatsApp(context: Context, message: String) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
        val chooser = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(waIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent.createChooser(chooser, "Teklif Özetini Paylaş"))
            } catch (_: Exception) {
            }
        }
    }

    fun openGoogleMaps(context: Context, lat: Double, lng: Double, label: String) {
        val encodedLabel = URLEncoder.encode(label, "UTF-8")
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedLabel)")
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
            }
        }
    }

    fun dialPhone(context: Context, number: String) {
        val clean = number.replace(" ", "")
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
        } catch (_: Exception) {
        }
    }

    fun buildCostSummaryText(
        inputs: CalculatorInputs,
        breakdown: CostBreakdown,
        originCityName: String
    ): String {
        return buildString {
            appendLine("🕌 *ARABANLA UMRE — MALİYET ÖZETİ*")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine("📍 Başlangıç: $originCityName")
            appendLine("🛣️ Mesafe: ${formatKm(breakdown.oneWayKm)} tek yön / ${formatKm(breakdown.roundTripKm)} gidiş-dönüş")
            appendLine("🚗 Araç: ${inputs.carCount} | 👥 Kişi: ${inputs.personCount}")
            appendLine("📅 Süre: ${inputs.totalDays} gün (Mekke ${inputs.makkahNights} gece / Medine ${inputs.madinahNights} gece)")
            appendLine("💱 Kurlar: 1 USD = ${inputs.usdToTry} TL | 1 SAR = ${inputs.sarToTry} TL")
            appendLine()
            appendLine("💰 *TOPLAM MALİYET*")
            appendLine("• TL: ${formatTry(breakdown.totalTry)}")
            appendLine("• USD: ${formatUsd(breakdown.totalUsd)}")
            appendLine("• SAR: ${formatSar(breakdown.totalSar)}")
            appendLine()
            appendLine("👤 *KİŞİ BAŞI MALİYET*")
            appendLine("• TL: ${formatTry(breakdown.perPersonTry)}")
            appendLine("• USD: ${formatUsd(breakdown.perPersonUsd)}")
            appendLine("• SAR: ${formatSar(breakdown.perPersonSar)}")
            appendLine()
            appendLine("✈️ Uçaklı Umre Turu (~1.430 - 1.795 USD/kişi) ile kıyaslandığında kişi başı yaklaşık *${formatUsd(breakdown.savingsUsdMin)} - ${formatUsd(breakdown.savingsUsdMax)}* tasarruf!")
        }
    }
}
