package id.bict.juragancupang.domain.model

import kotlin.math.abs

/** Formats internal thousand-unit coin values into Indonesian Rupiah strings. */
object CurrencyFmt {
    /** Full Indonesian Rupiah format: e.g. 420 -> "Rp 420.000", 1250 -> "Rp 1.250.000". */
    fun full(amountK: Int): String {
        val rupiah = amountK.toLong() * 1000L
        val absStr = abs(rupiah).toString()
        val sb = StringBuilder(absStr.length + 4)
        for (i in absStr.indices) {
            if (i > 0 && (absStr.length - i) % 3 == 0) sb.append('.')
            sb.append(absStr[i])
        }
        return if (rupiah < 0) "-Rp $sb" else "Rp $sb"
    }

    /** Compact Rupiah format for tight buttons/chips: e.g. 30 -> "Rp 30rb", 1250 -> "Rp 1,2jt", 4000 -> "Rp 4jt". */
    fun compact(amountK: Int): String {
        val absK = abs(amountK)
        val prefix = if (amountK < 0) "-Rp " else "Rp "
        return when {
            absK >= 1000 -> {
                val millions = absK / 1000
                val rem = (absK % 1000) / 100
                if (rem == 0) "${prefix}${millions}jt" else "${prefix}${millions},${rem}jt"
            }
            else -> "${prefix}${absK}rb"
        }
    }
}
