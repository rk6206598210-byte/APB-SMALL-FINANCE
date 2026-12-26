package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToLong

data class EmiBreakdown(
    val monthlyEmi: Long,
    val principal: Long,
    val totalInterest: Long,
    val totalPayable: Long,
)

/**
 * Formats an integer rupee amount using standard Indian digit grouping (e.g., 1,25,000).
 */
fun formatInr(amount: Long, includeSymbol: Boolean = true): String {
    val negative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val grouped = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val restGrouped = rest.reversed().chunked(2).joinToString(",").reversed()
        "$restGrouped,$lastThree"
    }
    val prefix = buildString {
        if (negative) append("-")
        if (includeSymbol) append("₹")
    }
    return "$prefix$grouped"
}

/**
 * Standard reducing-balance EMI calculation.
 */
fun calculateEmi(
    principalAmount: Long,
    annualRatePercent: Double,
    tenureMonths: Int,
): EmiBreakdown {
    val safePrincipal = principalAmount.coerceAtLeast(0L)
    val safeMonths = tenureMonths.coerceAtLeast(1)
    if (safePrincipal == 0L) {
        return EmiBreakdown(0L, 0L, 0L, 0L)
    }
    val monthlyRate = annualRatePercent / 12.0 / 100.0
    val emiDouble = if (monthlyRate <= 0.0) {
        safePrincipal.toDouble() / safeMonths
    } else {
        val factor = (1.0 + monthlyRate).pow(safeMonths.toDouble())
        safePrincipal * monthlyRate * factor / (factor - 1.0)
    }
    val monthlyEmi = emiDouble.roundToLong()
    val totalPayable = monthlyEmi * safeMonths
    val totalInterest = (totalPayable - safePrincipal).coerceAtLeast(0L)
    return EmiBreakdown(
        monthlyEmi = monthlyEmi,
        principal = safePrincipal,
        totalInterest = totalInterest,
        totalPayable = totalPayable,
    )
}

fun generateReferenceCode(timestampMillis: Long): String {
    val suffix = (timestampMillis % 100_000L).toString().padStart(5, '0')
    return "LS-$suffix"
}

fun formatSubmittedDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    return formatter.format(Date(timestampMillis))
}

fun formatMaskedMobile(mobile: String): String {
    return if (mobile.length == 10) {
        "${mobile.substring(0, 5)} ${mobile.substring(5)}"
    } else {
        mobile
    }
}

private val PAN_REGEX = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")

fun isValidPan(pan: String): Boolean {
    return PAN_REGEX.matches(pan.trim().uppercase(Locale.ENGLISH))
}

fun formatMaskedPan(pan: String): String {
    val clean = pan.trim().uppercase(Locale.ENGLISH)
    return when {
        clean.isEmpty() -> "Nahi diya"
        clean.length == 10 -> "${clean.take(5)}****${clean.takeLast(1)}"
        else -> clean
    }
}

private val UPI_REGEX = Regex("^[a-zA-Z0-9._\\-]{2,256}@[a-zA-Z]{2,64}$")

fun isValidUpiId(upiId: String): Boolean {
    return UPI_REGEX.matches(upiId.trim())
}

fun generatePaymentTxnRef(timestampMillis: Long): String {
    val suffix = (timestampMillis % 1_000_000L).toString().padStart(6, '0')
    return "PAY-$suffix"
}

enum class CibilBand(val label: String, val guidance: String) {
    EXCELLENT("Excellent", "Loan approval ki bahut achhi sambhavna"),
    GOOD("Good", "Achha credit score — standard dar par loan"),
    FAIR("Fair", "Medium risk — review ya extra document lag sakta hai"),
    LOW("Low", "High risk — co-applicant ya security ki zarurat pad sakti hai"),
}

fun classifyCibilScore(score: Int): CibilBand = when {
    score >= 750 -> CibilBand.EXCELLENT
    score >= 700 -> CibilBand.GOOD
    score >= 650 -> CibilBand.FAIR
    else -> CibilBand.LOW
}

fun emiToIncomePercent(estimatedEmi: Long, monthlyIncome: Long): Int {
    if (monthlyIncome <= 0L) return 0
    return ((estimatedEmi.toDouble() / monthlyIncome.toDouble()) * 100.0)
        .toInt()
        .coerceIn(0, 999)
}
