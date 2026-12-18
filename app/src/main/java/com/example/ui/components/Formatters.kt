package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.Carrier9MobileBg
import com.example.ui.theme.Carrier9MobileFg
import com.example.ui.theme.CarrierAirtelBg
import com.example.ui.theme.CarrierAirtelFg
import com.example.ui.theme.CarrierGloBg
import com.example.ui.theme.CarrierGloFg
import com.example.ui.theme.CarrierMtnBg
import com.example.ui.theme.CarrierMtnFg
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

fun formatNgn(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "₦${formatter.format(amount)}"
}

fun formatDataSize(mb: Int): String {
    if (mb <= 0) return "0 MB"
    return if (mb >= 1024) {
        val gb = mb / 1024.0
        if (mb % 1024 == 0) {
            "${mb / 1024} GB"
        } else {
            String.format(Locale.US, "%.1f GB", gb)
        }
    } else {
        "$mb MB"
    }
}

fun formatDaysRemaining(expiryMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diff = expiryMillis - nowMillis
    if (diff <= 0L) return "Expired"
    val days = ceil(diff / (24.0 * 60.0 * 60.0 * 1000.0)).toInt()
    return if (days == 1) "1 day left" else "$days days left"
}

fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

data class CarrierStyle(
    val containerColor: Color,
    val contentColor: Color,
    val accentDot: Color
)

fun getCarrierStyle(carrier: String): CarrierStyle {
    return when {
        carrier.equals("MTN", ignoreCase = true) -> CarrierStyle(
            containerColor = CarrierMtnBg,
            contentColor = CarrierMtnFg,
            accentDot = Color(0xFFFFC107)
        )
        carrier.equals("Airtel", ignoreCase = true) -> CarrierStyle(
            containerColor = CarrierAirtelBg,
            contentColor = CarrierAirtelFg,
            accentDot = Color(0xFFE53935)
        )
        carrier.equals("Glo", ignoreCase = true) -> CarrierStyle(
            containerColor = CarrierGloBg,
            contentColor = CarrierGloFg,
            accentDot = Color(0xFF2E7D32)
        )
        carrier.equals("9mobile", ignoreCase = true) -> CarrierStyle(
            containerColor = Carrier9MobileBg,
            contentColor = Carrier9MobileFg,
            accentDot = Color(0xFF00897B)
        )
        else -> CarrierStyle(
            containerColor = Color(0xFFE0F2F1),
            contentColor = Color(0xFF09302D),
            accentDot = Color(0xFF00C896)
        )
    }
}
